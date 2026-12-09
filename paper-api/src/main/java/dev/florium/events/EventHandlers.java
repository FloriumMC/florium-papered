package dev.florium.events;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.ListIterator;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.jetbrains.annotations.NotNull;

/**
 * A list of event handlers, stored per-event. Based on lahwran's fevents.
 */
@org.jetbrains.annotations.ApiStatus.Internal
public final class EventHandlers {

    private final HandlerList owner;

    /**
     * Handler array. This field being an array is the key to this system's
     * speed.
     */
    private static final RegisteredListener[] EMPTY = new RegisteredListener[0];
    private static final EventPriority[] PRIORITIES = EventPriority.values();
    private volatile RegisteredListener[] handlers = EMPTY;

    /**
     * Dynamic handler lists. These are changed using register() and
     * unregister() and publish a new handler array immediately when they change.
     */
    private final EnumMap<EventPriority, ArrayList<RegisteredListener>> handlerslots;

    /**
     * List of all HandlerLists which have been created, for use in bakeAll()
     */
    private static final ArrayList<EventHandlers> allLists = new ArrayList<>();

    /**
     * Event types which have instantiated a {@link HandlerList}.
     */
    private static final java.util.Set<String> EVENT_TYPES = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final java.util.Set<String> EVENT_TYPE_VIEW = java.util.Collections.unmodifiableSet(EVENT_TYPES);

    /** Returns the live, read-only event type registry used by listener diagnostics. */
    public static java.util.Set<String> eventTypes() {
        return EVENT_TYPE_VIEW;
    }


    /**
     * Bake all handler lists. Best used just after all normal event
     * registration is complete, ie just after all plugins are loaded if
     * you're using fevents in a plugin system.
     */
    public static void bakeAll() {
        synchronized (allLists) {
            for (EventHandlers h : allLists) {
                h.owner.bake();
            }
        }
    }

    /**
     * Unregister all listeners from all handler lists.
     */
    public static void unregisterAll() {
        synchronized (allLists) {
            for (EventHandlers h : allLists) {
                synchronized (h.owner) {
                    for (List<RegisteredListener> list : h.handlerslots.values()) {
                        list.clear();
                    }
                    h.handlers = EMPTY;
                }
            }
        }
    }

    /**
     * Unregister a specific plugin's listeners from all handler lists.
     *
     * @param plugin plugin to unregister
     */
    public static void unregisterAll(@NotNull Plugin plugin) {
        synchronized (allLists) {
            for (EventHandlers h : allLists) {
                h.owner.unregister(plugin);
            }
        }
    }

    /**
     * Unregister a specific listener from all handler lists.
     *
     * @param listener listener to unregister
     */
    public static void unregisterAll(@NotNull Listener listener) {
        synchronized (allLists) {
            for (EventHandlers h : allLists) {
                h.owner.unregister(listener);
            }
        }
    }

    /**
     * Create a new handler list and initialize using EventPriority.
     * <p>
     * The HandlerList is then added to meta-list for use in bakeAll()
     */
    public EventHandlers(HandlerList owner) {
        this.owner = owner;
        java.lang.StackWalker.getInstance(java.util.EnumSet.of(java.lang.StackWalker.Option.RETAIN_CLASS_REFERENCE), 4)
            .walk(s -> s.filter(f -> Event.class.isAssignableFrom(f.getDeclaringClass())).findFirst())
            .map(f -> f.getDeclaringClass().getName())
            .ifPresent(EVENT_TYPES::add);

        handlerslots = new EnumMap<>(EventPriority.class);
        for (EventPriority o : EventPriority.values()) {
            handlerslots.put(o, new ArrayList<>());
        }
    }

    public void track() {
        synchronized (allLists) {
            allLists.add(this);
        }
    }

    /**
     * Register a new listener in this handler list
     *
     * @param listener listener to register
     */
    public synchronized void register(@NotNull RegisteredListener listener) {
        if (handlerslots.get(listener.getPriority()).contains(listener))
            throw new IllegalStateException("This listener is already registered to priority " + listener.getPriority().toString());
        handlerslots.get(listener.getPriority()).add(listener);
        this.rebuild();
    }

    /**
     * Register a collection of new listeners in this handler list
     *
     * @param listeners listeners to register
     */
    public void registerAll(@NotNull Collection<RegisteredListener> listeners) {
        for (RegisteredListener listener : listeners) {
            register(listener);
        }
    }

    /**
     * Remove a listener from a specific order slot
     *
     * @param listener listener to remove
     */
    public synchronized void unregister(@NotNull RegisteredListener listener) {
        if (handlerslots.get(listener.getPriority()).remove(listener)) {
            this.rebuild();
        }
    }

    /**
     * Remove a specific plugin's listeners from this handler
     *
     * @param plugin plugin to remove
     */
    public synchronized void unregister(@NotNull Plugin plugin) {
        boolean changed = false;
        for (List<RegisteredListener> list : handlerslots.values()) {
            for (ListIterator<RegisteredListener> i = list.listIterator(); i.hasNext();) {
                if (i.next().getPlugin().equals(plugin)) {
                    i.remove();
                    changed = true;
                }
            }
        }
        if (changed) this.rebuild();
    }

    /**
     * Remove a specific listener from this handler
     *
     * @param listener listener to remove
     */
    public synchronized void unregister(@NotNull Listener listener) {
        boolean changed = false;
        for (List<RegisteredListener> list : handlerslots.values()) {
            for (ListIterator<RegisteredListener> i = list.listIterator(); i.hasNext();) {
                if (i.next().getListener().equals(listener)) {
                    i.remove();
                    changed = true;
                }
            }
        }
        if (changed) this.rebuild();
    }

    /**
     * Bake HashMap and ArrayLists to 2d array - does nothing if not necessary
     */
    public synchronized void bake() {
        // Mutations already publish the complete snapshot. Dispatch never needs to bake.
    }

    private void rebuild() {
        int size = 0;
        for (EventPriority priority : PRIORITIES) size += this.handlerslots.get(priority).size();
        if (size == 0) {
            this.handlers = EMPTY;
            return;
        }
        RegisteredListener[] baked = new RegisteredListener[size];
        int index = 0;
        for (EventPriority priority : PRIORITIES) {
            ArrayList<RegisteredListener> slot = this.handlerslots.get(priority);
            for (int i = 0; i < slot.size(); i++) baked[index++] = slot.get(i);
        }
        this.handlers = baked;
    }

    /**
     * Get the baked registered listeners associated with this handler list
     *
     * @return the array of registered listeners
     */
    public @NotNull RegisteredListener @NotNull [] getRegisteredListeners() {
        return this.handlers;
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
        ArrayList<RegisteredListener> listeners = new ArrayList<RegisteredListener>();
        synchronized (allLists) {
            for (EventHandlers h : allLists) {
                synchronized (h.owner) {
                    for (List<RegisteredListener> list : h.handlerslots.values()) {
                        for (RegisteredListener listener : list) {
                            if (listener.getPlugin().equals(plugin)) {
                                listeners.add(listener);
                            }
                        }
                    }
                }
            }
        }
        return listeners;
    }

    /**
     * Get a list of all handler lists for every event type
     *
     * @return the list of all handler lists
     */
    @NotNull
    public static ArrayList<HandlerList> getHandlerLists() {
        synchronized (allLists) {
            ArrayList<HandlerList> lists = new ArrayList<>(allLists.size());
            for (EventHandlers handlers : allLists) {
                lists.add(handlers.owner);
            }
            return lists;
        }
    }
}
