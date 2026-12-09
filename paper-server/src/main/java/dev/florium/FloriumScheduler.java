package dev.florium;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;

public final class FloriumScheduler {
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(
        Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 1)),
        new ThreadFactoryBuilder().setNameFormat("Florium Scheduler Thread - %1$d").setDaemon(true).build());
    private static final Queue<Runnable> QUEUE = new ConcurrentLinkedQueue<>();
    private static volatile boolean stopped;
    private static final Runnable BOUNDARY = () -> {};
    private static boolean flushing;

    private FloriumScheduler() {
    }

    public static void async(final Runnable runnable) {
        EXECUTOR.execute(runnable);
    }

    static <T> CompletableFuture<T> submit(final Supplier<T> task) {
        dev.florium.tick.VerticalTickCoordinator coordinator = dev.florium.tick.VerticalTicks.existing();
        return coordinator == null ? CompletableFuture.supplyAsync(task, EXECUTOR) : coordinator.submit(dev.florium.tick.VerticalTickCoordinator.Lane.COLLISIONS, task);
    }

    public static void run(final Runnable runnable) {
        if (!stopped) {
            QUEUE.offer(runnable);
            if (stopped) {
                QUEUE.remove(runnable);
            }
        }
    }

    public static void flushQueue() {
        if (flushing || stopped) {
            return;
        }
        flushing = true;
        QUEUE.offer(BOUNDARY);
        try {
            Runnable runnable;
            while ((runnable = QUEUE.poll()) != null && runnable != BOUNDARY) {
                try {
                    runnable.run();
                } catch (final RuntimeException exception) {
                    LogUtils.getLogger().error("Florium main-thread task failed", exception);
                }
            }
        } finally {
            flushing = false;
        }
    }

    public static void requestEntityCollisions(final LivingEntity entity) {
        ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(entity, "Cannot request entity collisions off-thread");
        AsyncEntityCollisions.request(entity);
    }

    public static void tick() {
        ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread("Cannot process Florium tick off-thread");
        flushQueue();
        AsyncEntityCollisions.tick();
    }

    public static void shutdown() {
        stopped = true;
        dev.florium.tick.VerticalTicks.shutdown();
        AsyncEntityCollisions.shutdown();
        AsyncPathfinding.shutdown();
        QUEUE.clear();
        EXECUTOR.shutdownNow();
    }
}
