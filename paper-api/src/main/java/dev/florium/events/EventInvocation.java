package dev.florium.events;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.RegisteredListener;
import org.jetbrains.annotations.ApiStatus;

/** A unary handler, bound once at registration, like the Leet event bus invokers. */
@ApiStatus.Internal
public final class EventInvocation {
    private static final MethodHandle EXECUTE;
    private static final MethodHandle CALL_EVENT;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            EXECUTE = lookup.findVirtual(EventExecutor.class, "execute", MethodType.methodType(void.class, Listener.class, Event.class));
            CALL_EVENT = lookup.findVirtual(RegisteredListener.class, "callEvent", MethodType.methodType(void.class, Event.class));
        } catch (ReflectiveOperationException ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    private final MethodHandle target;
    private final Class<? extends Event> eventClass;
    private final boolean ignoreCancelled;
    private final boolean legacy;

    private EventInvocation(MethodHandle target, Class<? extends Event> eventClass, boolean ignoreCancelled, boolean legacy) {
        this.target = target;
        this.eventClass = eventClass;
        this.ignoreCancelled = ignoreCancelled;
        this.legacy = legacy;
    }

    public static EventInvocation create(RegisteredListener registration, Listener listener, EventExecutor executor, boolean ignoreCancelled) {
        // Timings and third-party subclasses must retain their callEvent overrides.
        if (registration.getClass() != RegisteredListener.class) {
            return new EventInvocation(CALL_EVENT.bindTo(registration), Event.class, false, false);
        }
        if (executor instanceof EventExecutorFactory.HandleExecutor handle) {
            return new EventInvocation(handle.target.bindTo(listener), handle.eventClass, ignoreCancelled, handle.legacy);
        }
        return new EventInvocation(EXECUTE.bindTo(executor).bindTo(listener), Event.class, ignoreCancelled, false);
    }

    public void call(Event event) throws Throwable {
        if (!this.eventClass.isInstance(event)) return;
        if (this.ignoreCancelled && event instanceof Cancellable cancellable && cancellable.isCancelled()) return;
        try {
            this.target.invokeExact(event);
        } catch (Throwable ex) {
            if (this.legacy) throw new EventException(ex);
            throw ex;
        }
    }
}
