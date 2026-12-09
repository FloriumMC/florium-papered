package dev.florium;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A per-search copy. All construction happens on the tick thread; workers only read it. */
public final class PathfindingSnapshot implements CollisionGetter {
    private final Long2ObjectOpenHashMap<PalettedContainer<BlockState>> sections = new Long2ObjectOpenHashMap<>();
    private final LongOpenHashSet loadedChunks = new LongOpenHashSet();
    private final Long2ObjectOpenHashMap<VoxelShape> floorShapes = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<VoxelShape> entityShapes = new Long2ObjectOpenHashMap<>();
    private final int minY;
    private final int height;
    private final int minSection;
    private final int maxSection;
    private final double sourceX;
    private final double sourceZ;
    private final double borderMinX;
    private final double borderMaxX;
    private final double borderMinZ;
    private final double borderMaxZ;
    private final VoxelShape borderShape;

    public PathfindingSnapshot(final Level level, final ChunkAccess[][] chunks, final int centerX, final int centerZ,
                               final Mob mob, final int captureMinY, final int captureMaxY, final CollisionGetter shapeSource) {
        this.minY = level.getMinY();
        this.height = level.getHeight();
        this.minSection = Math.max(level.getMinSectionY(), captureMinY >> 4);
        this.maxSection = Math.min(level.getMaxSectionY(), captureMaxY >> 4);
        final long sectionCount = (long)chunks.length * (chunks.length == 0 ? 0 : chunks[0].length)
            * (this.maxSection - this.minSection + 1);
        if (sectionCount > 512) {
            throw new IllegalArgumentException("Pathfinding snapshot exceeds section budget");
        }
        this.sourceX = mob.getX();
        this.sourceZ = mob.getZ();
        final WorldBorder border = level.getWorldBorder();
        this.borderMinX = border.getMinX();
        this.borderMaxX = border.getMaxX();
        this.borderMinZ = border.getMinZ();
        this.borderMaxZ = border.getMaxZ();
        this.borderShape = border.getCollisionShape();
        final CollisionContext context = CollisionContext.of(mob);
        final java.util.Map<BlockState, Boolean> captureStates = new java.util.IdentityHashMap<>();
        final java.util.function.Predicate<BlockState> capture = state -> captureStates.computeIfAbsent(state, key ->
            needsShapeCapture(key) && (!(key.is(Blocks.WATER) || key.is(Blocks.LAVA)) || mob.canStandOnFluid(key.getFluidState())));
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < chunks.length; ++x) {
            for (int z = 0; z < chunks[x].length; ++z) {
                final ChunkAccess chunk = chunks[x][z];
                if (chunk == null) {
                    continue;
                }
                final int chunkX = centerX + x;
                final int chunkZ = centerZ + z;
                this.loadedChunks.add(ChunkPos.pack(chunkX, chunkZ));
                for (int y = this.minSection; y <= this.maxSection; ++y) {
                    final LevelChunkSection section = chunk.getSection(level.getSectionIndexFromSectionY(y));
                    this.sections.put(SectionPos.asLong(chunkX, y, chunkZ), section.getStates().florium$readSnapshot());
                    if (!section.getStates().maybeHas(capture)) {
                        continue;
                    }
                    for (int dy = 0; dy < 16; ++dy) {
                        for (int dz = 0; dz < 16; ++dz) {
                            for (int dx = 0; dx < 16; ++dx) {
                                final BlockState state = section.getBlockState(dx, dy, dz);
                                if (capture.test(state)) {
                                    if (this.entityShapes.size() >= 32768) {
                                        throw new IllegalArgumentException("Pathfinding snapshot exceeds dynamic shape budget");
                                    }
                                    pos.set((chunkX << 4) + dx, (y << 4) + dy, (chunkZ << 4) + dz);
                                    this.floorShapes.put(pos.asLong(), state.getCollisionShape(shapeSource, pos));
                                    this.entityShapes.put(pos.asLong(), state.getCollisionShape(shapeSource, pos, context));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean needsShapeCapture(final BlockState state) {
        return state.getBlock().hasDynamicShape() || state.hasBlockEntity() || state.is(Blocks.POWDER_SNOW)
            || state.is(Blocks.SCAFFOLDING) || state.is(Blocks.LIGHT) || state.is(Blocks.WATER) || state.is(Blocks.LAVA);
    }

    @Override
    public BlockState getBlockStateIfLoaded(final BlockPos pos) {
        if (this.isOutsideBuildHeight(pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (!this.loadedChunks.contains(ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4))
            || (pos.getY() >> 4) < this.minSection || (pos.getY() >> 4) > this.maxSection) {
            return null;
        }
        final PalettedContainer<BlockState> section = this.sections.get(SectionPos.asLong(pos));
        return section == null ? Blocks.AIR.defaultBlockState() : section.get(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
    }

    @Override
    public BlockState getBlockState(final BlockPos pos) {
        final BlockState state = this.getBlockStateIfLoaded(pos);
        return state == null ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    public FluidState getFluidIfLoaded(final BlockPos pos) {
        final BlockState state = this.getBlockStateIfLoaded(pos);
        return state == null ? null : state.getFluidState();
    }

    @Override
    public FluidState getFluidState(final BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    public VoxelShape floorShape(final BlockPos pos) {
        final VoxelShape captured = this.floorShapes.get(pos.asLong());
        return captured == null ? this.getBlockState(pos).getCollisionShape(this, pos) : captured;
    }

    @Override
    public boolean noCollision(final Entity ignored, final AABB box) {
        final VoxelShape testShape = Shapes.create(box);
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(box.minX) - 1; x <= Mth.floor(box.maxX) + 1; ++x) {
            for (int z = Mth.floor(box.minZ) - 1; z <= Mth.floor(box.maxZ) + 1; ++z) {
                for (int y = Mth.floor(box.minY) - 1; y <= Mth.floor(box.maxY) + 1; ++y) {
                    pos.set(x, y, z);
                    final VoxelShape captured = this.entityShapes.get(pos.asLong());
                    final VoxelShape shape = captured == null ? this.floorShape(pos) : captured;
                    if (!shape.isEmpty() && Shapes.joinIsNotEmpty(shape.move(pos), testShape, BooleanOp.AND)) {
                        return false;
                    }
                }
            }
        }
        final double margin = Math.max(Math.max(box.getXsize(), box.getZsize()), 1.0);
        final double distance = Math.min(Math.min(this.sourceX - this.borderMinX, this.borderMaxX - this.sourceX),
            Math.min(this.sourceZ - this.borderMinZ, this.borderMaxZ - this.sourceZ));
        return !(distance < margin * 2 && this.sourceX > this.borderMinX - margin && this.sourceX < this.borderMaxX + margin
            && this.sourceZ > this.borderMinZ - margin && this.sourceZ < this.borderMaxZ + margin)
            || !Shapes.joinIsNotEmpty(this.borderShape, testShape, BooleanOp.AND);
    }

    @Override public int getMinY() { return this.minY; }
    @Override public int getHeight() { return this.height; }
    @Override public BlockEntity getBlockEntity(final BlockPos pos) { return null; }
    @Override public BlockGetter getChunkForCollisions(final int x, final int z) { return this; }
    @Override public List<VoxelShape> getEntityCollisions(final Entity entity, final AABB box) { return List.of(); }
    @Override public WorldBorder getWorldBorder() { throw new UnsupportedOperationException("Use captured border collision data"); }
}
