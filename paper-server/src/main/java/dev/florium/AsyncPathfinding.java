package dev.florium;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.level.pathfinder.Path;

public final class AsyncPathfinding {
    private static final int WORKERS = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 1));
    private static final Semaphore SLOTS = new Semaphore(16);
    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(WORKERS, WORKERS, 0L, TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(16), new ThreadFactoryBuilder().setNameFormat("Florium PathFinder - %1$d").setDaemon(true).build());

    private AsyncPathfinding() {
    }

    /** Prepares on the caller's tick thread, computes on a worker. Null requests synchronous fallback. */
    public static CompletableFuture<Path> trySubmit(final Supplier<Function<BooleanSupplier, Path>> prepare) {
        if (!SLOTS.tryAcquire()) {
            return null;
        }
        try {
            final Function<BooleanSupplier, Path> search = prepare.get();
            final Job job = new Job(search);
            EXECUTOR.execute(job);
            return job.future;
        } catch (final IllegalArgumentException | java.util.concurrent.RejectedExecutionException exception) {
            SLOTS.release();
            return null;
        } catch (final RuntimeException | Error exception) {
            SLOTS.release();
            throw exception;
        }
    }

    static void shutdown() {
        for (final Runnable task : EXECUTOR.shutdownNow()) {
            final Job job = (Job)task;
            SLOTS.release();
            job.future.cancel(false);
        }
    }

    private static final class Job implements Runnable {
        private final CompletableFuture<Path> future = new CompletableFuture<>();
        private final Function<BooleanSupplier, Path> search;

        private Job(final Function<BooleanSupplier, Path> search) {
            this.search = search;
            this.future.whenComplete((path, failure) -> {
                if (this.future.isCancelled() && EXECUTOR.remove(this)) {
                    SLOTS.release();
                }
            });
        }

        @Override
        public void run() {
            Path result = null;
            Throwable failure = null;
            try {
                if (!this.future.isCancelled()) {
                    result = this.search.apply(() -> this.future.isCancelled() || Thread.currentThread().isInterrupted());
                }
            } catch (final Throwable throwable) {
                failure = throwable;
            } finally {
                SLOTS.release();
            }
            if (failure != null) {
                this.future.completeExceptionally(failure);
            } else {
                this.future.complete(result);
            }
        }
    }
}
