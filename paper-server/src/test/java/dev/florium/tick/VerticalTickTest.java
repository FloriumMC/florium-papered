package dev.florium.tick;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VerticalTickTest {
    @Test
    void ownerServicesWorkerCallbacksWhileAwaitingTheSamePhase() {
        Thread owner = Thread.currentThread();
        try (VerticalTickCoordinator tick = new VerticalTickCoordinator(owner)) {
            CompletableFuture<Integer> work = tick.submit(VerticalTickCoordinator.Lane.PLANTS, () -> {
                assertNotSame(owner, Thread.currentThread());
                return tick.invokeOnMain(() -> { assertSame(owner, Thread.currentThread()); return 42; });
            });
            assertEquals(42, tick.await(work.orTimeout(3, TimeUnit.SECONDS)));
        }
    }

    @Test
    void nestedSubmissionFromBukkitCallbackCannotQueueBehindItsWaitingWorker() {
        try (VerticalTickCoordinator tick = new VerticalTickCoordinator(Thread.currentThread())) {
            CompletableFuture<Integer> work = tick.submit(VerticalTickCoordinator.Lane.GENERAL, () -> tick.invokeOnMain(() -> tick.await(tick.submit(VerticalTickCoordinator.Lane.GENERAL, () -> 7))));
            assertEquals(7, tick.await(work.orTimeout(3, TimeUnit.SECONDS)));
        }
    }

    @Test
    void recursiveWaitingForTheOuterWorkerIsRejectedRatherThanDeadlocking() {
        try (VerticalTickCoordinator tick = new VerticalTickCoordinator(Thread.currentThread())) {
            AtomicReference<CompletableFuture<Integer>> outer = new AtomicReference<>();
            CompletableFuture<Integer> work = tick.submit(VerticalTickCoordinator.Lane.GENERAL, () -> tick.invokeOnMain(() -> {
                assertThrows(IllegalStateException.class, () -> tick.await(outer.get()));
                return 9;
            }));
            outer.set(work);
            assertEquals(9, tick.await(work.orTimeout(3, TimeUnit.SECONDS)));
        }
    }

    @Test
    void blockedPlantLaneDoesNotBlockOtherSubsystems() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch started = new CountDownLatch(1);
        try (VerticalTickCoordinator tick = new VerticalTickCoordinator(Thread.currentThread())) {
            CompletableFuture<Integer> plants = tick.submit(VerticalTickCoordinator.Lane.PLANTS, () -> {
                started.countDown();
                try { if (!release.await(3, TimeUnit.SECONDS)) throw new AssertionError("release timed out"); }
                catch (InterruptedException ex) { throw new RuntimeException(ex); }
                return 1;
            });
            assertTrue(started.await(3, TimeUnit.SECONDS));
            assertEquals(2, tick.await(tick.submit(VerticalTickCoordinator.Lane.COLLISIONS, () -> 2).orTimeout(3, TimeUnit.SECONDS)));
            release.countDown();
            assertEquals(1, tick.await(plants));
        } finally { release.countDown(); }
    }

    @Test
    void callbackExceptionsPropagateAndDoNotPoisonTheQueue() {
        try (VerticalTickCoordinator tick = new VerticalTickCoordinator(Thread.currentThread())) {
            CompletableFuture<Integer> failed = tick.submit(VerticalTickCoordinator.Lane.GENERAL, () -> tick.invokeOnMain(() -> { throw new IllegalArgumentException("failure"); }));
            assertThrows(java.util.concurrent.CompletionException.class, () -> tick.await(failed.orTimeout(3, TimeUnit.SECONDS)));
            assertEquals(12, tick.await(tick.submit(VerticalTickCoordinator.Lane.GENERAL, () -> tick.invokeOnMain(() -> 12)).orTimeout(3, TimeUnit.SECONDS)));
        }
    }

    @Test
    void shutdownReleasesWorkersWaitingForMainThreadCalls() throws Exception {
        VerticalTickCoordinator tick = new VerticalTickCoordinator(Thread.currentThread());
        CountDownLatch started = new CountDownLatch(1);
        CompletableFuture<Integer> work = tick.submit(VerticalTickCoordinator.Lane.GENERAL, () -> {
            started.countDown();
            return tick.invokeOnMain(() -> 1);
        });
        assertTrue(started.await(3, TimeUnit.SECONDS));
        tick.close();
        assertThrows(java.util.concurrent.ExecutionException.class, () -> work.get(3, TimeUnit.SECONDS));
        assertThrows(java.util.concurrent.RejectedExecutionException.class, () -> tick.submit(VerticalTickCoordinator.Lane.GENERAL, () -> 1));
    }

    @Test
    void phaseFailureStillServicesOtherWorkersBeforeLeavingTheBarrier() {
        try (VerticalTickCoordinator tick = new VerticalTickCoordinator(Thread.currentThread())) {
            java.util.concurrent.atomic.AtomicBoolean committed = new java.util.concurrent.atomic.AtomicBoolean();
            CompletableFuture<Integer> failed = tick.submit(VerticalTickCoordinator.Lane.PLANTS, () -> { throw new IllegalArgumentException("failure"); });
            CompletableFuture<Integer> other = tick.submit(VerticalTickCoordinator.Lane.COLLISIONS, () -> tick.invokeOnMain(() -> {
                committed.set(true);
                return 1;
            }));
            assertThrows(java.util.concurrent.CompletionException.class, () -> tick.awaitAll(failed.orTimeout(3, TimeUnit.SECONDS), other.orTimeout(3, TimeUnit.SECONDS)));
            assertTrue(committed.get());
            assertTrue(other.isDone());
        }
    }

    @Test
    void cropCalculationMatchesVanillaGrowthAndCrowdingRules() {
        byte[] soil = {3, 3, 3, 3, 3, 3, 3, 3, 3};
        // Hydrated 3x3 soil gives speed 10: floor(25/10 + 1) = 3.
        assertTrue(AsyncCropTicks.grows(soil, 0, 0, 100, 0.3F));
        assertFalse(AsyncCropTicks.grows(soil, 0, 0, 100, 0.34F));
        // Diagonal crop halves speed: floor(25/5 + 1) = 6.
        assertFalse(AsyncCropTicks.grows(soil, 0, 1, 100, 0.3F));
        assertTrue(AsyncCropTicks.grows(soil, 0, 1, 100, 0.15F));
        assertFalse(AsyncCropTicks.grows(soil, 0, (1 << 1) | (1 << 3), 100, 0.2F));
        assertFalse(AsyncCropTicks.grows(soil, 0, 0, 0, 0));
        assertTrue(AsyncCropTicks.grows(soil, 0, 0, 200, 0.6F));
    }
}
