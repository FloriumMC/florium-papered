package dev.florium.tick;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Captured on the tick thread. Ray workers only see the copied block palettes and height. */
public final class ExplosionSnapshot {
    private static final float MAX_RADIUS = 8.0F;
    private final LevelHeightAccessor height;
    private final Long2ObjectOpenHashMap<Section> sections = new Long2ObjectOpenHashMap<>();

    private ExplosionSnapshot(final ServerLevel level) {
        this.height = LevelHeightAccessor.create(level.getMinY(), level.getHeight());
    }

    public static @Nullable ExplosionSnapshot capture(final ServerLevel level, final Vec3 center, final float radius) {
        if (Thread.currentThread() != level.getServer().getRunningThread() || level.captureBlockStates || level.captureTreeGeneration
            || !(radius > 0.0F && radius <= MAX_RADIUS) || !center.isFinite() || !level.isInWorldBounds(BlockPos.containing(center))) {
            return null;
        }

        // A ray starts with at most 1.3 * radius power and travels 0.3 blocks per 0.225 power.
        // Include the entire reachable area, plus room for rounding.
        double reach = 2.0 * radius + 1.0;
        int minX = Math.max(-Level.MAX_LEVEL_SIZE, Mth.floor(center.x - reach)) >> 4;
        int maxX = Math.min(Level.MAX_LEVEL_SIZE - 1, Mth.floor(center.x + reach)) >> 4;
        int minZ = Math.max(-Level.MAX_LEVEL_SIZE, Mth.floor(center.z - reach)) >> 4;
        int maxZ = Math.min(Level.MAX_LEVEL_SIZE - 1, Mth.floor(center.z + reach)) >> 4;
        int minY = Math.max(level.getMinY(), Mth.floor(center.y - reach)) >> 4;
        int maxY = Math.min(level.getMaxY(), Mth.floor(center.y + reach)) >> 4;
        ExplosionSnapshot snapshot = new ExplosionSnapshot(level);
        for (int x = minX; x <= maxX; ++x) {
            for (int z = minZ; z <= maxZ; ++z) {
                LevelChunk chunk = level.getChunkSource().getChunkAtIfLoadedImmediately(x, z);
                if (chunk == null) {
                    return null;
                }
                for (int y = minY; y <= maxY; ++y) {
                    LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(y));
                    snapshot.sections.put(SectionPos.asLong(x, y, z), new Section(section.hasOnlyAir(), section.getStates().florium$readSnapshot()));
                }
            }
        }
        return snapshot;
    }

    public boolean isInWorldBounds(final BlockPos pos) {
        return pos.isInsideBuildHeightAndWorldBoundsHorizontal(this.height);
    }

    public BlockState getBlockState(final BlockPos pos) {
        long key = SectionPos.asLong(pos);
        Section section = this.sections.get(key);
        if (section == null) {
            throw new IllegalStateException("Explosion ray exceeded its captured sections at " + pos);
        }
        return section.empty ? Blocks.AIR.defaultBlockState() : section.states.get(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
    }

    public boolean isCurrent(final ServerLevel level) {
        if (level.captureBlockStates || level.captureTreeGeneration) {
            return false;
        }
        for (var entry : this.sections.long2ObjectEntrySet()) {
            long key = entry.getLongKey();
            LevelChunk chunk = level.getChunkSource().getChunkAtIfLoadedImmediately(SectionPos.x(key), SectionPos.z(key));
            if (chunk == null) {
                return false;
            }
            LevelChunkSection current = chunk.getSection(chunk.getSectionIndexFromSectionY(SectionPos.y(key)));
            Section captured = entry.getValue();
            if (current.hasOnlyAir() != captured.empty || !current.getStates().florium$isSnapshotCurrent(captured.states)) {
                return false;
            }
        }
        return true;
    }

    private record Section(boolean empty, PalettedContainer<BlockState> states) {
    }
}
