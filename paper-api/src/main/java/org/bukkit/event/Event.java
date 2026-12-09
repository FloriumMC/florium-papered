package org.bukkit.event;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an event.
 * <br>
 * All events require a static method named getHandlerList() which returns the same {@link HandlerList} as {@link #getHandlers()}.
 *
 * @see PluginManager#callEvent(Event)
 * @see PluginManager#registerEvents(Listener,Plugin)
 */
public abstract class Event {

    private boolean isAsync;
    private Event floriumNextInstance;
    private int floriumDispatchDepth;

    /**
     * The default constructor is defined for cleaner code. This constructor
     * assumes the event is synchronous.
     */
    public Event() {
        this(false);
    }

    /**
     * This constructor is used to explicitly declare an event as synchronous
     * or asynchronous.
     *
     * @param isAsync {@code true} indicates the event will fire asynchronously, {@code false}
     *     by default from default constructor
     */
    public Event(boolean isAsync) {
        this.isAsync = isAsync;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected void floriumInit() {
        this.isAsync = false;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected void floriumInit(boolean async) {
        this.isAsync = async;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    public final Event floriumNextInstance() {
        return this.floriumNextInstance;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    public final void floriumNextInstance(Event next) {
        this.floriumNextInstance = next;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    public final boolean floriumIsDispatching() {
        return this.floriumDispatchDepth != 0;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    public final void floriumEnterDispatch() {
        this.floriumDispatchDepth++;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    public final void floriumExitDispatch() {
        this.floriumDispatchDepth--;
    }

    /**
     * Calls the event and tests if cancelled.
     *
     * @return {@code false} if event was cancelled, if cancellable. otherwise {@code true}.
     */
    public boolean callEvent() {
        return dev.florium.events.EventHooks.callEvent(this);
    }

    /**
     * Convenience method for providing a user-friendly identifier. By
     * default, it is the event's class's {@linkplain Class#getSimpleName()
     * simple name}.
     *
     * @return name of this event
     */
    @NotNull
    public String getEventName() {
        return this.getClass().getSimpleName();
    }

    @NotNull
    @Deprecated
    public abstract HandlerList getHandlers();

    /**
     * Any custom event that should not be synchronized with other events must
     * use the specific constructor. These are the caveats of using an
     * asynchronous event:
     * <ul>
     * <li>The event is never fired from inside code triggered by a
     *     synchronous event. Attempting to do so results in an {@link
     *     IllegalStateException}.
     * <li>However, asynchronous event handlers may fire synchronous or
     *     asynchronous events
     * <li>The event may be fired multiple times simultaneously and in any
     *     order.
     * <li>Any newly registered or unregistered handler is ignored after an
     *     event starts execution.
     * <li>The handlers for this event may block for any length of time.
     * <li>Some implementations may selectively declare a specific event use
     *     as asynchronous. This behavior should be clearly defined.
     * </ul>
     *
     * @return {@code false} by default, {@code true} if the event fires asynchronously
     */
    public final boolean isAsynchronous() {
        return this.isAsync;
    }

    public enum Result {

        /**
         * Deny the event. Depending on the event, the action indicated by the
         * event will either not take place or will be reverted. Some actions
         * may not be denied.
         */
        DENY,
        /**
         * Neither deny nor allow the event. The server will proceed with its
         * normal handling.
         */
        DEFAULT,
        /**
         * Allow / Force the event. The action indicated by the event will
         * take place if possible, even if the server would not normally allow
         * the action. Some actions may not be allowed.
         */
        ALLOW
    }
}
