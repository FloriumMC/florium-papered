package dev.florium.tick;

/** One coordinator per server, shared across worlds and partitioned by subsystem rather than region. */
public final class VerticalTicks {
    private static volatile VerticalTickCoordinator coordinator;
    private VerticalTicks() { }

    public static synchronized VerticalTickCoordinator get(Thread owner) {
        if (coordinator == null) coordinator = new VerticalTickCoordinator(owner);
        return coordinator;
    }

    public static VerticalTickCoordinator existing() { return coordinator; }

    public static synchronized void shutdown() {
        if (coordinator != null) coordinator.close();
    }
}
