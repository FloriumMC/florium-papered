package org.bukkit.event.entity;

import org.bukkit.entity.Bat;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a bat attempts to sleep or wake up from its slumber.
 * <p>
 * If this event is cancelled, the Bat will not toggle its sleep
 * state.
 */
public class BatToggleSleepEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private boolean awake;

    private boolean cancelled;

    @ApiStatus.Internal
    public BatToggleSleepEvent(@NotNull Bat bat, boolean awake) {
        super(bat);
        this.awake = awake;
    }

    /**
     * Get whether the bat is attempting to awaken.
     *
     * @return {@code true} if trying to awaken, {@code false} otherwise
     */
    public boolean isAwake() {
        return this.awake;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<BatToggleSleepEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_BatToggleSleepEvent(@NotNull Bat bat, boolean awake) {
        this.awake = false;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(bat);
        this.awake = awake;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static BatToggleSleepEvent build(@NotNull Bat bat, boolean awake) {
        BatToggleSleepEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new BatToggleSleepEvent(bat, awake);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_BatToggleSleepEvent(bat, awake);
        }
        return floriumEvent;
    }
}
