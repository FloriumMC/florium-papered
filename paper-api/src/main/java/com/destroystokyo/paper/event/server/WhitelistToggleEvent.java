package com.destroystokyo.paper.event.server;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * This event is fired when whitelist is toggled
 *
 * @author Mark Vainomaa
 */
@NullMarked
public class WhitelistToggleEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private boolean enabled;

    @ApiStatus.Internal
    public WhitelistToggleEvent(final boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Gets whether whitelist is going to be enabled or not
     *
     * @return Whether whitelist is going to be enabled or not
     */
    public boolean isEnabled() {
        return this.enabled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<WhitelistToggleEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_server_WhitelistToggleEvent(final boolean enabled) {
        this.enabled = false;
        super.floriumInit();
        this.enabled = enabled;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static WhitelistToggleEvent build(final boolean enabled) {
        WhitelistToggleEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new WhitelistToggleEvent(enabled);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_server_WhitelistToggleEvent(enabled);
        }
        return floriumEvent;
    }
}
