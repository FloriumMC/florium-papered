package dev.florium.events;

import com.destroystokyo.paper.util.SneakyThrow;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/** Resolves method handles once, while listeners are being registered. */
@ApiStatus.Internal
@NullMarked
public final class EventExecutorFactory {
    private EventExecutorFactory() {
    }

    public static EventExecutor create(Method method, Class<? extends Event> eventClass) {
        return create(method, eventClass, false);
    }

    static EventExecutor createLegacy(Method method, Class<? extends Event> eventClass) {
        return create(method, eventClass, true);
    }

    private static EventExecutor create(Method method, Class<? extends Event> eventClass, boolean legacy) {
        try {
            MethodHandle target = MethodHandles.lookup().unreflect(method);
            if (Modifier.isStatic(method.getModifiers())) {
                target = MethodHandles.dropArguments(target, 0, Listener.class);
            }
            target = target.asType(MethodType.methodType(void.class, Listener.class, Event.class));
            return new HandleExecutor(method, target, eventClass, legacy);
        } catch (IllegalAccessException ex) {
            throw new AssertionError(ex);
        }
    }

    static final class HandleExecutor implements EventExecutor {
        final Method method;
        final MethodHandle target;
        final Class<? extends Event> eventClass;
        final boolean legacy;

        HandleExecutor(Method method, MethodHandle target, Class<? extends Event> eventClass, boolean legacy) {
            this.method = method;
            this.target = target;
            this.eventClass = eventClass;
            this.legacy = legacy;
        }

        @Override
        public void execute(Listener listener, Event event) throws EventException {
            if (!this.eventClass.isInstance(event)) return;
            try {
                this.target.invokeExact(listener, event);
            } catch (Throwable ex) {
                if (this.legacy) throw new EventException(ex);
                SneakyThrow.sneaky(ex);
            }
        }

        @Override
        public String toString() {
            return "MethodHandleEventExecutor['" + this.method + "']";
        }
    }
}
