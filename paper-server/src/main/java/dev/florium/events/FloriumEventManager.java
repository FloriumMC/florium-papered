package dev.florium.events;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import org.bukkit.Server;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.jetbrains.annotations.NotNull;

public class FloriumEventManager {

    private final Server server;

    public FloriumEventManager(Server server) {
        this.server = server;
    }



    // SimplePluginManager
    public void callEvent(@NotNull Event event) {
        dev.florium.tick.VerticalTickCoordinator worker = dev.florium.tick.VerticalTickCoordinator.currentWorker();
        if (!event.isAsynchronous() && worker != null && !this.server.isPrimaryThread()) {
            worker.invokeOnMain(() -> { this.callEvent(event); return null; });
            return;
        }
        EventInstance.enter(event);
        try {
            this.dispatchEvent(event);
        } finally {
            EventInstance.exit(event);
        }
    }

    private void dispatchEvent(@NotNull Event event) {
        // we should not reach here so...
        // if (event.isAsynchronous() && this.server.isPrimaryThread()) {
        //     throw new IllegalStateException(event.getEventName() + " may only be triggered asynchronously.");
        // } else if (!event.isAsynchronous() && !this.server.isPrimaryThread() && !this.server.isStopping()) {
        //     throw new IllegalStateException(event.getEventName() + " may only be triggered synchronously.");
        // }

        // if (event instanceof Cancellable cancellable) {
        //     cancellable.setCancelled(false);
        // }

        HandlerList handlers = event.getHandlers();
        RegisteredListener[] listeners = handlers.getRegisteredListeners();

        for (int i = 0; i < listeners.length; i++) {
            RegisteredListener registration = listeners[i];
            if (!registration.getPlugin().isEnabled()) {
                continue;
            }

            try {
                registration.floriumDispatch(event);
            } catch (AuthorNagException ex) {
                Plugin plugin = registration.getPlugin();

                if (plugin.isNaggable()) {
                    plugin.setNaggable(false);

                    this.server.getLogger().log(Level.SEVERE, String.format(
                        "Nag author(s): '%s' of '%s' about the following: %s",
                        plugin.getPluginMeta().getAuthors(),
                        plugin.getPluginMeta().getDisplayName(),
                        ex.getMessage()
                    ));
                }
            } catch (Throwable ex) {
                String msg = "Could not pass event " + event.getEventName() + " to " + registration.getPlugin().getPluginMeta().getDisplayName();
                this.server.getLogger().log(Level.SEVERE, msg, ex);
                if (!(event instanceof ServerExceptionEvent)) { // We don't want to cause an endless event loop
                    this.callEvent(ServerExceptionEvent.build(msg, ex, registration.getPlugin(), registration.getListener(), event));
                }
            }
        }
    }

    public HandlerList getHandlersFor(Event event) {
        return event.getHandlers();
    }

    public void registerEvents(@NotNull Listener listener, @NotNull Plugin plugin) {
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register " + listener + " while not enabled");
        }

        for (Map.Entry<Class<? extends Event>, Set<RegisteredListener>> entry : EventHooks.createRegisteredListeners(listener, plugin).entrySet()) {
            EventHooks.getEventListeners(entry.getKey()).registerAll(entry.getValue());
        }

    }

    public void registerEvent(@NotNull Class<? extends Event> event, @NotNull Listener listener, @NotNull EventPriority priority, @NotNull EventExecutor executor, @NotNull Plugin plugin) {
        this.registerEvent(event, listener, priority, executor, plugin, false);
    }

    public void registerEvent(@NotNull Class<? extends Event> event, @NotNull Listener listener, @NotNull EventPriority priority, @NotNull EventExecutor executor, @NotNull Plugin plugin, boolean ignoreCancelled) {
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register " + event + " while not enabled");
        }

        EventHooks.getEventListeners(event).register(new RegisteredListener(listener, executor, priority, plugin, ignoreCancelled));
    }

    @NotNull
    public Map<Class<? extends Event>, Set<RegisteredListener>> createRegisteredListeners(@NotNull Listener listener, @NotNull Plugin plugin) {
        return EventHooks.createRegisteredListeners(listener, plugin);
    }

    public void clearEvents() {
        HandlerList.unregisterAll();
    }
}
