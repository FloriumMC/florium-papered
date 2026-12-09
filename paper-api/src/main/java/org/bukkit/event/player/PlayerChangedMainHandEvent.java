package org.bukkit.event.player;

import com.destroystokyo.paper.event.player.PlayerClientOptionsChangeEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.MainHand;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player changes their main hand in the client settings.
 *
 * @apiNote Obsolete and replaced by {@link PlayerClientOptionsChangeEvent}.
 */
@ApiStatus.Obsolete
public class PlayerChangedMainHandEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private MainHand newMainHand;

    @ApiStatus.Internal
    public PlayerChangedMainHandEvent(@NotNull Player player, @NotNull MainHand newMainHand) {
        super(player);
        this.newMainHand = newMainHand;
    }

    /**
     * Gets the new main hand of the player. The old hand is still momentarily
     * available via {@link Player#getMainHand()}.
     *
     * @return the new {@link MainHand} of the player
     * @apiNote has never been functional since its implementation and simply returns the old main hand.
     * The method is left in this broken state to not break compatibility with plugins that relied on this fact.
     * Use {@link #getNewMainHand()} instead or migrate to {@link PlayerClientOptionsChangeEvent#getMainHand()}.
     */
    @NotNull
    public MainHand getMainHand() {
        return this.newMainHand == MainHand.LEFT ? MainHand.RIGHT : MainHand.LEFT;
    }

    /**
     * Gets the new main hand of the player.
     *
     * @return the new {@link MainHand} of the player
     */
    @NotNull
    public MainHand getNewMainHand() {
        return this.newMainHand;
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
    private static final dev.florium.events.EventInstance<PlayerChangedMainHandEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerChangedMainHandEvent(@NotNull Player player, @NotNull MainHand newMainHand) {
        this.newMainHand = null;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.newMainHand = newMainHand;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerChangedMainHandEvent build(@NotNull Player player, @NotNull MainHand newMainHand) {
        PlayerChangedMainHandEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerChangedMainHandEvent(player, newMainHand);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerChangedMainHandEvent(player, newMainHand);
        }
        return floriumEvent;
    }
}
