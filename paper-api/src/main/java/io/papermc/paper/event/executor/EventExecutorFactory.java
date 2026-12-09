package io.papermc.paper.event.executor;

import java.lang.reflect.Method;
import org.bukkit.event.Event;
import org.bukkit.plugin.EventExecutor;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/** Compatibility facade for the Florium event executor factory. */
@ApiStatus.Internal
@NullMarked
public final class EventExecutorFactory {
    private EventExecutorFactory() {
    }

    public static EventExecutor create(final Method method, final Class<? extends Event> eventClass) {
        return dev.florium.events.EventExecutorFactory.create(method, eventClass);
    }
}
