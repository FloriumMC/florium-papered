package dev.florium.events;

import org.bukkit.event.Event;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/** Keeps reusable events in an intrusive per-thread chain, without slots or list storage. */
@ApiStatus.Internal
public final class EventInstance<T extends Event> {
    private final ThreadLocal<T> instances = new ThreadLocal<>();

    @SuppressWarnings("unchecked")
    public @Nullable T acquire() {
        for (T event = this.instances.get(); event != null; event = (T) event.floriumNextInstance()) {
            if (!event.floriumIsDispatching()) return event;
        }
        return null;
    }

    public void retain(T event) {
        Event head = this.instances.get();
        if (head == null) {
            this.instances.set(event);
            return;
        }
        while (head.floriumNextInstance() != null) {
            head = head.floriumNextInstance();
        }
        head.floriumNextInstance(event);
    }

    public static void enter(Event event) {
        event.floriumEnterDispatch();
    }

    public static void exit(Event event) {
        event.floriumExitDispatch();
    }
}
