package org.bukkit.event;

import java.util.ArrayList;
import java.util.Collection;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.jetbrains.annotations.NotNull;

/**
 * A list of event handlers, stored per-event. Based on lahwran's fevents.
 */
public class HandlerList {

    private final dev.florium.events.EventHandlers handlers;

    /**
     * Bake all handler lists. Best used just after all normal event
     * registration is complete, ie just after all plugins are loaded if
     * you're using fevents in a plugin system.
     */
    public static void bakeAll() {
        dev.florium.events.EventHandlers.bakeAll();
    }

    /**
     * Unregister all listeners from all handler lists.
     */
    public static void unregisterAll() {
        dev.florium.events.EventHandlers.unregisterAll();
    }

    /**
     * Unregister a specific plugin's listeners from all handler lists.
     *
     * @param plugin plugin to unregister
     */
    public static void unregisterAll(@NotNull Plugin plugin) {
        dev.florium.events.EventHandlers.unregisterAll(plugin);
    }

    /**
     * Unregister a specific listener from all handler lists.
     *
     * @param listener listener to unregister
     */
    public static void unregisterAll(@NotNull Listener listener) {
        dev.florium.events.EventHandlers.unregisterAll(listener);
    }

    /**
     * Create a new handler list and initialize using EventPriority.
     * <p>
     * The HandlerList is then added to meta-list for use in bakeAll()
     */
    public HandlerList() {
        this.handlers = new dev.florium.events.EventHandlers(this);
        this.handlers.track();
    }

    /**
     * Register a new listener in this handler list
     *
     * @param listener listener to register
     */
    public synchronized void register(@NotNull RegisteredListener listener) {
        this.handlers.register(listener);
    }

    /**
     * Register a collection of new listeners in this handler list
     *
     * @param listeners listeners to register
     */
    public void registerAll(@NotNull Collection<RegisteredListener> listeners) {
        for (RegisteredListener listener : listeners) {
            this.register(listener);
        }
    }

    /**
     * Remove a listener from a specific order slot
     *
     * @param listener listener to remove
     */
    public synchronized void unregister(@NotNull RegisteredListener listener) {
        this.handlers.unregister(listener);
    }

    /**
     * Remove a specific plugin's listeners from this handler
     *
     * @param plugin plugin to remove
     */
    public synchronized void unregister(@NotNull Plugin plugin) {
        this.handlers.unregister(plugin);
    }

    /**
     * Remove a specific listener from this handler
     *
     * @param listener listener to remove
     */
    public synchronized void unregister(@NotNull Listener listener) {
        this.handlers.unregister(listener);
    }

    /**
     * Bake HashMap and ArrayLists to 2d array - does nothing if not necessary
     */
    public synchronized void bake() {
        this.handlers.bake();
    }

    /**
     * Get the baked registered listeners associated with this handler list
     *
     * @return the array of registered listeners
     */
    public @NotNull RegisteredListener @NotNull [] getRegisteredListeners() {
        return this.handlers.getRegisteredListeners();
    }

    /**
     * {@return whether this handler list has any listeners}
     */
    public boolean hasListeners() {
        return this.getRegisteredListeners().length != 0;
    }

    /**
     * Get a specific plugin's registered listeners associated with this
     * handler list
     *
     * @param plugin the plugin to get the listeners of
     * @return the list of registered listeners
     */
    @NotNull
    public static ArrayList<RegisteredListener> getRegisteredListeners(@NotNull Plugin plugin) {
        return dev.florium.events.EventHandlers.getRegisteredListeners(plugin);
    }

    /**
     * Get a list of all handler lists for every event type
     *
     * @return the list of all handler lists
     */
    @NotNull
    public static ArrayList<HandlerList> getHandlerLists() {
        return dev.florium.events.EventHandlers.getHandlerLists();
    }
}
