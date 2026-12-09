package dev.florium;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Normal
class AsyncNavigationTest {
    @Test
    void pendingNavigationCanTickAndStopWithoutBeingResurrected() throws Exception {
        AsyncPathfindingTest.onTick(() -> {
            final TestNavigation navigation = navigation();
            final CompletableFuture<Path> worker = navigation.next;
            assertTrue(navigation.moveTo(5, 0, 0, 1));
            assertFalse(navigation.isDone());
            navigation.tick(); // Pending navigation has no next node yet.
            navigation.stop();
            assertTrue(worker.isCancelled());
            worker.complete(path(5));
            FloriumScheduler.flushQueue();
            assertTrue(navigation.isDone());
            assertNull(navigation.getPath());
            return null;
        });
    }

    @Test
    void newTargetSupersedesOldRequestAndAppliesOnlyLatestResult() throws Exception {
        AsyncPathfindingTest.onTick(() -> {
            final TestNavigation navigation = navigation();
            final CompletableFuture<Path> first = navigation.next;
            assertTrue(navigation.moveTo(5, 0, 0, 1));
            navigation.next = new CompletableFuture<>();
            final CompletableFuture<Path> second = navigation.next;
            assertTrue(navigation.moveTo(8, 0, 0, 1));
            assertTrue(first.isCancelled());
            second.complete(path(8));
            assertNull(navigation.getPath()); // Worker completion cannot mutate navigation directly.
            FloriumScheduler.flushQueue();
            assertEquals(new BlockPos(8, 0, 0), navigation.getPath().getTarget());
            navigation.stop();
            return null;
        });
    }

    @Test
    void removedMobRejectsCompletedPath() throws Exception {
        AsyncPathfindingTest.onTick(() -> {
            final Mob mob = mock(Mob.class);
            final TestNavigation navigation = navigation(mob);
            assertTrue(navigation.moveTo(5, 0, 0, 1));
            when(mob.isRemoved()).thenReturn(true);
            navigation.next.complete(path(5));
            FloriumScheduler.flushQueue();
            assertTrue(navigation.isDone());
            assertNull(navigation.getPath());
            return null;
        });
    }

    private static TestNavigation navigation() {
        return navigation(mock(Mob.class));
    }

    private static TestNavigation navigation(final Mob mob) {
        final Level level = mock(Level.class);
        when(mob.level()).thenReturn(level);
        when(mob.position()).thenReturn(Vec3.ZERO);
        final TestNavigation navigation = new TestNavigation(mob, level);
        when(mob.getNavigation()).thenReturn(navigation);
        return navigation;
    }

    private static Path path(final int x) {
        return new Path(new ArrayList<>(List.of(new Node(0, 0, 0), new Node(x, 0, 0))), new BlockPos(x, 0, 0), true);
    }

    private static final class TestNavigation extends PathNavigation {
        CompletableFuture<Path> next = new CompletableFuture<>();

        TestNavigation(final Mob mob, final Level level) {
            super(mob, level);
        }

        @Override
        public Path createPath(final BlockPos target, final int range) {
            // Supply a controllable worker result to exercise the navigation lifecycle independently of world generation.
            try {
                final Field prepared = PathNavigation.class.getDeclaredField("floriumPrepared");
                prepared.setAccessible(true);
                prepared.set(this, this.next);
            } catch (final ReflectiveOperationException exception) {
                throw new AssertionError(exception);
            }
            return null;
        }

        @Override protected PathFinder createPathFinder(final int limit) { return new PathFinder(mock(NodeEvaluator.class), limit); }
        @Override protected Vec3 getTempMobPos() { return Vec3.ZERO; }
        @Override protected boolean canUpdatePath() { return true; }
        @Override protected void trimPath() { }
        @Override public boolean canNavigateGround() { return true; }
    }
}
