package dev.florium.tick;

import java.util.EnumMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Supplier;

/** Workers consume snapshots; all live-world access must go through invokeOnMain. */
public final class VerticalTickCoordinator implements AutoCloseable {
    public enum Lane { PLANTS, COLLISIONS, EXPLOSIONS, GENERAL }
    private static final ThreadLocal<VerticalTickCoordinator> CURRENT = new ThreadLocal<>();
    private final Thread owner;
    private final EnumMap<Lane, ThreadPoolExecutor> executors = new EnumMap<>(Lane.class);
    private final ConcurrentLinkedQueue<MainCall<?>> calls = new ConcurrentLinkedQueue<>();
    private volatile boolean closed;
    private int callbackDepth;

    public VerticalTickCoordinator(Thread owner) {
        this.owner = java.util.Objects.requireNonNull(owner);
        for (Lane lane : Lane.values()) {
            int workers = switch (lane) {
                case COLLISIONS, EXPLOSIONS -> Math.max(1, Math.min(2, Runtime.getRuntime().availableProcessors() - 1));
                default -> 1;
            };
            this.executors.put(lane, new ThreadPoolExecutor(workers, workers, 0L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(64), task -> {
                Thread thread = new Thread(() -> {
                    CURRENT.set(this);
                    try { task.run(); } finally { CURRENT.remove(); }
                }, "Florium-" + lane.name().toLowerCase(java.util.Locale.ROOT));
                thread.setDaemon(true);
                return thread;
            }));
        }
    }

    public static VerticalTickCoordinator currentWorker() { return CURRENT.get(); }

    public <T> CompletableFuture<T> submit(Lane lane, Supplier<T> calculation) {
        if (this.closed) throw new RejectedExecutionException("Vertical tick stopped");
        CompletableFuture<T> result = new CompletableFuture<>();
        // A plugin callback may enter another phase. Do not queue behind its waiting worker.
        if (Thread.currentThread() == this.owner && this.callbackDepth != 0) {
            complete(result, calculation);
            return result;
        }
        this.executors.get(lane).execute(new Work<>(this, result, calculation));
        return result;
    }

    public <T> T invokeOnMain(Supplier<T> action) {
        if (Thread.currentThread() == this.owner) return action.get();
        if (CURRENT.get() != this) throw new IllegalStateException("Not a managed tick worker");
        if (this.closed) throw new RejectedExecutionException("Vertical tick stopped");
        MainCall<T> call = new MainCall<>(action);
        this.calls.offer(call);
        if (this.closed && this.calls.remove(call)) call.result.completeExceptionally(new RejectedExecutionException("Vertical tick stopped"));
        LockSupport.unpark(this.owner);
        try {
            return call.result.get();
        } catch (InterruptedException ex) {
            call.result.cancel(false);
            this.calls.remove(call);
            Thread.currentThread().interrupt();
            throw new java.util.concurrent.CompletionException(ex);
        } catch (ExecutionException ex) {
            throw new java.util.concurrent.CompletionException(ex.getCause());
        }
    }

    /** Waits without occupying the thread needed to service synchronous worker callbacks. */
    public <T> T await(CompletableFuture<T> result) {
        this.checkOwner();
        if (this.callbackDepth != 0 && !result.isDone()) throw new IllegalStateException("A synchronous callback cannot await the worker that is waiting for it");
        while (!result.isDone()) {
            if (this.closed) throw new RejectedExecutionException("Vertical tick stopped");
            if (!this.drainOne()) LockSupport.parkNanos(this, 100_000L);
        }
        return result.join();
    }

    /** Joins a whole phase while continuing to service all lanes, including after a job failure. */
    public void awaitAll(CompletableFuture<?>... phase) {
        this.checkOwner();
        RuntimeException failure = null;
        for (CompletableFuture<?> result : phase) {
            try { this.await(result); }
            catch (java.util.concurrent.CompletionException | java.util.concurrent.CancellationException ex) {
                if (failure == null) failure = ex;
            }
        }
        if (failure != null) throw failure;
    }

    public void drainMainQueue() {
        this.checkOwner();
        // Bound normal pumping; await keeps pumping until its phase has completed.
        for (int i = 0; i < 1024 && this.drainOne(); i++) { }
    }

    private boolean drainOne() {
        MainCall<?> call = this.calls.poll();
        if (call == null) return false;
        if (!call.result.isCancelled()) {
            this.callbackDepth++;
            try { call.run(); } finally { this.callbackDepth--; }
        }
        return true;
    }

    void checkOwner() {
        if (Thread.currentThread() != this.owner) throw new IllegalStateException("Only the tick thread may await phases or change the world");
    }

    private static <T> void complete(CompletableFuture<T> result, Supplier<T> action) {
        try { result.complete(action.get()); } catch (Throwable ex) { result.completeExceptionally(ex); }
    }

    @Override
    public void close() {
        this.closed = true;
        MainCall<?> call;
        while ((call = this.calls.poll()) != null) call.result.completeExceptionally(new RejectedExecutionException("Vertical tick stopped"));
        for (ThreadPoolExecutor executor : this.executors.values()) {
            for (Runnable pending : executor.shutdownNow()) ((Work<?>) pending).result.cancel(false);
        }
        LockSupport.unpark(this.owner);
    }

    private record MainCall<T>(Supplier<T> action, CompletableFuture<T> result) {
        private MainCall(Supplier<T> action) { this(action, new CompletableFuture<>()); }
        private void run() { complete(this.result, this.action); }
    }

    private record Work<T>(VerticalTickCoordinator coordinator, CompletableFuture<T> result, Supplier<T> action) implements Runnable {
        @Override public void run() {
            if (!this.result.isCancelled()) complete(this.result, this.action);
            LockSupport.unpark(this.coordinator.owner);
        }
    }
}
