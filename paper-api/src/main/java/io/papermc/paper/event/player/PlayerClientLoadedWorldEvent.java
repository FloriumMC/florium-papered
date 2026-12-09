package io.papermc.paper.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when a player is marked as loaded.
 * <p>
 * This either happens when the player notifies the server after loading the world (closing the downloading terrain screen)
 * or when the player has not done so for 60 ticks after joining the server or respawning.
 */
@NullMarked
public class PlayerClientLoadedWorldEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private boolean timeout;

    @ApiStatus.Internal
    public PlayerClientLoadedWorldEvent(final Player player, final boolean timeout) {
        super(player);
        this.timeout = timeout;
    }

    /**
     * True if the event was triggered because the server has not been notified by the player
     * for 60 ticks after the player joined the server or respawned.
     *
     * @return true if the event was triggered because of a timeout
     */
    public boolean isTimeout() {
        return timeout;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerClientLoadedWorldEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerClientLoadedWorldEvent(final Player player, final boolean timeout) {
        this.timeout = false;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.timeout = timeout;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerClientLoadedWorldEvent build(final Player player, final boolean timeout) {
        PlayerClientLoadedWorldEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerClientLoadedWorldEvent(player, timeout);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerClientLoadedWorldEvent(player, timeout);
        }
        return floriumEvent;
    }
}
