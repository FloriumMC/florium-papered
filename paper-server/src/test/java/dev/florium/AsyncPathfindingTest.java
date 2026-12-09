package dev.florium;

import ca.spottedleaf.moonrise.common.util.TickThread;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@Normal
class AsyncPathfindingTest {
    @Test
    void stockEvaluatorsMatchSynchronousPathsWithoutWorkerAccessToLiveObjects() throws Exception {
        final List<Supplier<NodeEvaluator>> types = List.of(WalkNodeEvaluator::new, FlyNodeEvaluator::new,
            () -> new SwimNodeEvaluator(false), () -> new AmphibiousNodeEvaluator(true));
        for (int type = 0; type < types.size(); ++type) {
            final Fixture fixture = new Fixture(type >= 2);
            final NodeEvaluator evaluator = types.get(type).get();
            evaluator.setCanFloat(true);
            final PathFinder finder = new PathFinder(evaluator, 1024);
            final Set<BlockPos> targets = Set.of(new BlockPos(10, 1, 1));
            final Path expected = onTick(() -> finder.findPath(fixture.region, fixture.mob, targets, 16, 0, 1));
            assertNotNull(expected);
            assertTrue(expected.getNodeCount() > 1, evaluator.getClass().getSimpleName());
            final CountDownLatch release = new CountDownLatch(1);
            final List<CompletableFuture<Path>> blockers = occupyWorkers(release);
            try {
                final CompletableFuture<Path> future = onTick(() -> finder.findPathAsync(fixture.region, fixture.mob, targets, 16, 0, 1));
                assertFalse(future.isDone(), "The search should be queued, not executed on the tick thread");
                clearInvocations(fixture.mob, fixture.level, fixture.chunk);
                release.countDown();
                final Path actual = future.get(5, TimeUnit.SECONDS);
                assertNotNull(actual);
                // Vanilla may return a partial path when the search distance or node budget is exhausted.
                assertEquals(expected.canReach(), actual.canReach(), evaluator.getClass().getSimpleName());
                assertEquals(expected.nodes, actual.nodes, evaluator.getClass().getSimpleName());
                verifyNoInteractions(fixture.mob, fixture.level, fixture.chunk);
            } finally {
                release.countDown();
                for (final CompletableFuture<Path> blocker : blockers) {
                    blocker.get(5, TimeUnit.SECONDS);
                }
            }
        }
    }

    @Test
    void paletteSnapshotSurvivesLiveBlockChangesAndBlocksMissingChunks() throws Exception {
        final Fixture fixture = new Fixture(false);
        final BlockPos stone = new BlockPos(1, 0, 1);
        final PathfindingSnapshot snapshot = onTick(() -> fixture.region.florium$snapshot(fixture.mob, -16, 47));
        fixture.states.get(1).set(1, 0, 1, Blocks.AIR.defaultBlockState());
        assertEquals(Blocks.STONE.defaultBlockState(), snapshot.getBlockState(stone));
        assertNull(snapshot.getBlockStateIfLoaded(new BlockPos(32, 1, 1)));
        assertFalse(snapshot.noCollision(null, new AABB(1.1, 0, 1.1, 1.9, 0.9, 1.9)));
        assertTrue(snapshot.noCollision(null, new AABB(1.1, 1, 1.1, 1.9, 2.9, 1.9)));
    }

    @Test
    void liveValidationRejectsNewObstacle() throws Exception {
        final Fixture fixture = new Fixture(false);
        final PathFinder finder = new PathFinder(new WalkNodeEvaluator(), 1024);
        final Path path = onTick(() -> finder.findPath(fixture.region, fixture.mob, Set.of(new BlockPos(10, 1, 1)), 16, 0, 1));
        assertNotNull(path);
        assertTrue(onTick(() -> finder.florium$isPathValid(fixture.region, fixture.mob, path)));
        fixture.states.get(1).set(5, 1, 1, Blocks.STONE.defaultBlockState());
        assertFalse(onTick(() -> finder.florium$isPathValid(fixture.region, fixture.mob, path)));
    }

    @Test
    void missingStartAlwaysReleasesEvaluator() {
        final NodeEvaluator evaluator = mock(NodeEvaluator.class);
        final PathFinder finder = new PathFinder(evaluator, 10);
        assertNull(finder.findPath(mock(PathNavigationRegion.class), mock(Mob.class), Set.of(BlockPos.ZERO), 16, 0, 1));
        verify(evaluator).done();
    }

    @Test
    void queueBudgetRejectsBeforeCopyingAnotherSnapshot() throws Exception {
        final CountDownLatch release = new CountDownLatch(1);
        final List<CompletableFuture<Path>> tasks = new ArrayList<>();
        try {
            for (int i = 0; i < 16; ++i) {
                final CompletableFuture<Path> task = AsyncPathfinding.trySubmit(() -> cancelled -> {
                    try {
                        assertTrue(release.await(10, TimeUnit.SECONDS));
                    } catch (final InterruptedException exception) {
                        throw new AssertionError(exception);
                    }
                    return null;
                });
                assertNotNull(task);
                tasks.add(task);
            }
            final AtomicBoolean copied = new AtomicBoolean();
            assertNull(AsyncPathfinding.trySubmit(() -> {
                copied.set(true);
                return cancelled -> null;
            }));
            assertFalse(copied.get());
        } finally {
            release.countDown();
            for (final CompletableFuture<Path> task : tasks) {
                task.get(5, TimeUnit.SECONDS);
            }
        }
    }

    @Test
    void cancelledQueuedSearchReleasesCapacityImmediately() throws Exception {
        final CountDownLatch release = new CountDownLatch(1);
        final List<CompletableFuture<Path>> tasks = occupyWorkers(release);
        final AtomicBoolean cancelledSearchRan = new AtomicBoolean();
        try {
            final CompletableFuture<Path> cancelled = AsyncPathfinding.trySubmit(() -> abort -> {
                cancelledSearchRan.set(true);
                return null;
            });
            assertNotNull(cancelled);
            tasks.add(cancelled);
            while (tasks.size() < 16) {
                tasks.add(AsyncPathfinding.trySubmit(() -> abort -> null));
            }
            assertNull(AsyncPathfinding.trySubmit(() -> abort -> null));
            assertTrue(cancelled.cancel(false));
            final CompletableFuture<Path> replacement = AsyncPathfinding.trySubmit(() -> abort -> null);
            assertNotNull(replacement);
            tasks.add(replacement);
        } finally {
            release.countDown();
            for (final CompletableFuture<Path> task : tasks) {
                if (!task.isCancelled()) {
                    task.get(5, TimeUnit.SECONDS);
                }
            }
        }
        assertFalse(cancelledSearchRan.get());
    }

    private static List<CompletableFuture<Path>> occupyWorkers(final CountDownLatch release) throws Exception {
        final int workers = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 1));
        final CountDownLatch started = new CountDownLatch(workers);
        final List<CompletableFuture<Path>> futures = new ArrayList<>();
        for (int i = 0; i < workers; ++i) {
            futures.add(AsyncPathfinding.trySubmit(() -> cancelled -> {
                started.countDown();
                try {
                    if (!release.await(10, TimeUnit.SECONDS)) {
                        throw new AssertionError("Test worker timed out");
                    }
                } catch (final InterruptedException exception) {
                    throw new AssertionError(exception);
                }
                return null;
            }));
        }
        assertTrue(started.await(5, TimeUnit.SECONDS));
        return futures;
    }

    static <T> T onTick(final Supplier<T> work) throws Exception {
        final CompletableFuture<T> result = new CompletableFuture<>();
        new TickThread(() -> {
            try {
                result.complete(work.get());
            } catch (final Throwable throwable) {
                result.completeExceptionally(throwable);
            }
        }, "Florium pathfinding test tick").start();
        return result.get(10, TimeUnit.SECONDS);
    }

    private static final class Fixture {
        final Level level = mock(Level.class);
        final Mob mob = mock(Mob.class);
        final LevelChunk chunk = mock(LevelChunk.class);
        final List<PalettedContainer<BlockState>> states = new ArrayList<>();
        final PathNavigationRegion region;

        Fixture(final boolean water) {
            final ChunkSource chunks = mock(ChunkSource.class);
            when(this.level.getMinY()).thenReturn(-16);
            when(this.level.getHeight()).thenReturn(64);
            when(this.level.registryAccess()).thenReturn(org.bukkit.support.RegistryHelper.registryAccess());
            when(this.level.getMinSectionY()).thenReturn(-1);
            when(this.level.getMaxSectionY()).thenReturn(2);
            when(this.level.getSectionIndexFromSectionY(anyInt())).thenAnswer(call -> (int)call.getArgument(0) + 1);
            when(this.level.getChunkSource()).thenReturn(chunks);
            when(this.level.getWorldBorder()).thenReturn(new WorldBorder());
            when(chunks.getChunkNow(0, 0)).thenReturn(this.chunk);
            for (int index = 0; index < 4; ++index) {
                final PalettedContainer<BlockState> palette = new PalettedContainer<>(Blocks.AIR.defaultBlockState(),
                    Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY), null);
                this.states.add(palette);
                final LevelChunkSection section = mock(LevelChunkSection.class);
                when(section.getStates()).thenReturn(palette);
                when(section.getBlockState(anyInt(), anyInt(), anyInt())).thenAnswer(call ->
                    palette.get(call.getArgument(0), call.getArgument(1), call.getArgument(2)));
                when(this.chunk.getSection(index)).thenReturn(section);
            }
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    this.states.get(1).set(x, 0, z, Blocks.STONE.defaultBlockState());
                    if (water) {
                        for (int y = 1; y <= 4; ++y) {
                            this.states.get(1).set(x, y, z, Blocks.WATER.defaultBlockState());
                        }
                    }
                }
            }
            when(this.chunk.getBlockState(any(BlockPos.class))).thenAnswer(call -> {
                final BlockPos pos = call.getArgument(0);
                return pos.getY() < -16 || pos.getY() >= 48 ? Blocks.AIR.defaultBlockState()
                    : this.states.get((pos.getY() >> 4) + 1).get(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
            });
            when(this.chunk.getFluidState(any(BlockPos.class))).thenAnswer(call -> this.chunk.getBlockState(call.getArgument(0)).getFluidState());
            when(this.mob.level()).thenReturn(this.level);
            when(this.mob.getX()).thenReturn(1.5);
            when(this.mob.getY()).thenReturn(1.0);
            when(this.mob.getZ()).thenReturn(1.5);
            when(this.mob.getBlockY()).thenReturn(1);
            when(this.mob.blockPosition()).thenReturn(new BlockPos(1, 1, 1));
            when(this.mob.getBoundingBox()).thenReturn(new AABB(1.2, 1, 1.2, 1.8, 2.8, 1.8));
            when(this.mob.getBbWidth()).thenReturn(0.6F);
            when(this.mob.getBbHeight()).thenReturn(1.8F);
            when(this.mob.maxUpStep()).thenReturn(1.0F);
            when(this.mob.getMaxFallDistance()).thenReturn(3);
            when(this.mob.onGround()).thenReturn(true);
            when(this.mob.isInWater()).thenReturn(water);
            final Map<PathType, Float> costs = new EnumMap<>(PathType.class);
            for (final PathType type : PathType.values()) {
                costs.put(type, type.getMalus());
            }
            when(this.mob.getPathfindingMalus(any())).thenAnswer(call -> costs.get(call.getArgument(0)));
            doAnswer(call -> costs.put(call.getArgument(0), call.getArgument(1))).when(this.mob).setPathfindingMalus(any(), anyFloat());
            this.region = new PathNavigationRegion(this.level, new BlockPos(0, -16, 0), new BlockPos(15, 47, 15)) {
                @Override
                public BlockState getBlockState(final BlockPos pos) {
                    // EmptyLevelChunk returns air. Avoid constructing one, which requires a running server.
                    return pos.getX() < 0 || pos.getX() >= 16 || pos.getZ() < 0 || pos.getZ() >= 16
                        ? Blocks.AIR.defaultBlockState() : super.getBlockState(pos);
                }

                @Override
                public net.minecraft.world.level.material.FluidState getFluidState(final BlockPos pos) {
                    return this.getBlockState(pos).getFluidState();
                }
            };
        }
    }
}
