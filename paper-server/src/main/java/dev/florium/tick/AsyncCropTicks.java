package dev.florium.tick;

import java.util.ArrayDeque;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Experimental same-tick crop planning. No worker reads or mutates a live world. */
public final class AsyncCropTicks {
    public static final boolean ENABLED = Boolean.getBoolean("florium.vertical-plants");
    private static final int CAPACITY = 64;
    private final ServerLevel world;
    private volatile VerticalTickCoordinator coordinator;
    private final ArrayDeque<Batch> free = new ArrayDeque<>(2);
    private final ArrayDeque<Batch> running = new ArrayDeque<>(2);
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    private Batch active;

    public AsyncCropTicks(ServerLevel world) { this(world, null); }

    AsyncCropTicks(ServerLevel world, VerticalTickCoordinator coordinator) {
        this.world = world;
        this.coordinator = coordinator;
    }

    private VerticalTickCoordinator coordinator() {
        if (this.coordinator == null) this.coordinator = VerticalTicks.get(this.world.getServer().getRunningThread());
        return this.coordinator;
    }

    public boolean queue(BlockState state, BlockPos pos, RandomSource random) {
        this.coordinator().checkOwner();
        Block block = state.getBlock();
        if (block != Blocks.WHEAT && block != Blocks.CARROTS && block != Blocks.POTATOES) return false;
        CropBlock crop = (CropBlock) block;
        if (crop.isMaxAge(state) || this.world.getRawBrightness(pos, 0) < 9) return true;
        if (this.active == null) {
            if (this.free.isEmpty() && this.running.size() == 2) this.commitFirst();
            this.active = this.free.isEmpty() ? new Batch() : this.free.removeFirst();
        }
        Batch batch = this.active;
        int index = batch.size;
        if (!this.capture(batch, index, pos)) return false;
        batch.positions[index] = pos.asLong();
        batch.states[index] = state;
        batch.rolls[index] = random.nextFloat();
        batch.modifiers[index] = this.modifier(block);
        if (++batch.size == CAPACITY) this.submit();
        return true;
    }

    private int modifier(Block block) {
        return block == Blocks.CARROTS ? this.world.spigotConfig.carrotModifier : block == Blocks.POTATOES ? this.world.spigotConfig.potatoModifier : this.world.spigotConfig.wheatModifier;
    }

    private boolean capture(Batch batch, int index, BlockPos pos) {
        int base = index * 18;
        int x0 = pos.getX(), y0 = pos.getY(), z0 = pos.getZ();
        int offset = 0;
        for (int y = -1; y <= 0; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    BlockState state = this.world.getBlockStateIfLoaded(this.cursor.set(x0 + x, y0 + y, z0 + z));
                    if (state == null) return false;
                    batch.neighbors[base + offset++] = state;
                }
            }
        }
        for (int i = 0; i < 9; i++) {
            BlockState soil = batch.neighbors[base + i];
            batch.soil[index * 9 + i] = (byte) (!soil.is(BlockTags.GROWS_CROPS) ? 0 : soil.getValueOrElse(FarmlandBlock.MOISTURE, 0) > 0 ? 3 : 1);
        }
        Block crop = batch.neighbors[base + 13].getBlock();
        int mask = 0;
        for (int i = 0; i < 9; i++) if (batch.neighbors[base + 9 + i].is(crop)) mask |= 1 << i;
        batch.crowding[index] = mask;
        return true;
    }

    private void submit() {
        if (this.active == null || this.active.size == 0) return;
        Batch batch = this.active;
        this.active = null;
        VerticalTickCoordinator coordinator = this.coordinator();
        try {
            batch.future = coordinator.submit(VerticalTickCoordinator.Lane.PLANTS, batch);
        } catch (java.util.concurrent.RejectedExecutionException ex) {
            // Keep the current tick's work; overload never drops a growth attempt.
            batch.future = CompletableFuture.completedFuture(batch.get());
        }
        this.running.addLast(batch);
    }

    public void finish() {
        this.coordinator().checkOwner();
        this.submit();
        while (!this.running.isEmpty()) this.commitFirst();
    }

    private void commitFirst() {
        Batch batch = this.running.removeFirst();
        try {
            try { this.coordinator().await(batch.future); }
            catch (CompletionException ex) { batch.get(); }
            for (int i = 0; i < batch.size; i++) {
                this.cursor.set(batch.positions[i]);
                BlockState expected = batch.states[i];
                if (this.world.getBlockStateIfLoaded(this.cursor) != expected || this.world.getRawBrightness(this.cursor, 0) < 9) continue;
                boolean unchanged = this.modifier(expected.getBlock()) == batch.modifiers[i];
                int offset = i * 18;
                int n = 0;
                int x0 = this.cursor.getX(), y0 = this.cursor.getY(), z0 = this.cursor.getZ();
                for (int y = -1; y <= 0 && unchanged; y++) for (int x = -1; x <= 1 && unchanged; x++) for (int z = -1; z <= 1; z++) {
                    if (this.world.getBlockStateIfLoaded(this.cursor.set(x0 + x, y0 + y, z0 + z)) != batch.neighbors[offset + n++]) { unchanged = false; break; }
                }
                this.cursor.set(x0, y0, z0);
                boolean grow = batch.grow[i];
                if (!unchanged) {
                    if (!this.capture(batch, i, this.cursor)) continue;
                    grow = grows(batch.soil, i * 9, batch.crowding[i], this.modifier(expected.getBlock()), batch.rolls[i]);
                }
                if (grow) {
                    CropBlock crop = (CropBlock) expected.getBlock();
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(this.world, BlockPos.of(batch.positions[i]), crop.getStateForAge(crop.getAge(expected) + 1), Block.UPDATE_CLIENTS);
                }
            }
        } finally {
            java.util.Arrays.fill(batch.states, 0, batch.size, null);
            java.util.Arrays.fill(batch.neighbors, 0, batch.size * 18, null);
            batch.size = 0;
            batch.future = null;
            this.free.addLast(batch);
        }
    }

    static boolean grows(byte[] soil, int offset, int mask, int modifier, float roll) {
        float speed = 1.0F;
        for (int i = 0; i < 9; i++) speed += i == 4 ? soil[offset + i] : soil[offset + i] / 4.0F;
        boolean horizontal = (mask & ((1 << 1) | (1 << 7))) != 0;
        boolean vertical = (mask & ((1 << 3) | (1 << 5))) != 0;
        if ((horizontal && vertical) || (mask & ((1 << 0) | (1 << 2) | (1 << 6) | (1 << 8))) != 0) speed /= 2.0F;
        return roll < modifier / (100.0F * Math.floor(25.0F / speed + 1));
    }

    private static final class Batch implements Supplier<Batch> {
        final long[] positions = new long[CAPACITY];
        final BlockState[] states = new BlockState[CAPACITY];
        final BlockState[] neighbors = new BlockState[CAPACITY * 18];
        final byte[] soil = new byte[CAPACITY * 9];
        final int[] crowding = new int[CAPACITY], modifiers = new int[CAPACITY];
        final float[] rolls = new float[CAPACITY];
        final boolean[] grow = new boolean[CAPACITY];
        int size;
        CompletableFuture<Batch> future;
        @Override public Batch get() {
            for (int i = 0; i < this.size; i++) this.grow[i] = grows(this.soil, i * 9, this.crowding[i], this.modifiers[i], this.rolls[i]);
            return this;
        }
    }
}
