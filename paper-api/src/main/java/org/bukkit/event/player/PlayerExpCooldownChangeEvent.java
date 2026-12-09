package org.bukkit.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player's experience cooldown changes.
 */
public class PlayerExpCooldownChangeEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private ChangeReason reason;
    private int newCooldown;

    @ApiStatus.Internal
    public PlayerExpCooldownChangeEvent(@NotNull final Player player, int newCooldown, @NotNull ChangeReason reason) {
        super(player);
        this.newCooldown = newCooldown;
        this.reason = reason;
    }

    /**
     * Gets the reason for the change.
     *
     * @return The reason for the change
     */
    @NotNull
    public ChangeReason getReason() {
        return this.reason;
    }

    /**
     * Gets the new cooldown for the player.
     *
     * @return The new cooldown
     * @see Player#getExpCooldown()
     */
    public int getNewCooldown() {
        return this.newCooldown;
    }

    /**
     * Sets the new cooldown for the player.
     *
     * @param newCooldown The new cooldown to set
     * @see Player#setExpCooldown(int)
     */
    public void setNewCooldown(int newCooldown) {
        this.newCooldown = newCooldown;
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

    public enum ChangeReason {

        /**
         * The cooldown was set by picking up an experience orb.
         */
        PICKUP_ORB,
        /**
         * The cooldown was set by a plugin.
         *
         * @see Player#setExpCooldown(int)
         */
        PLUGIN;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerExpCooldownChangeEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerExpCooldownChangeEvent(@NotNull final Player player, int newCooldown, @NotNull ChangeReason reason) {
        this.reason = null;
        this.newCooldown = 0;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.newCooldown = newCooldown;
        this.reason = reason;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerExpCooldownChangeEvent build(@NotNull final Player player, int newCooldown, @NotNull ChangeReason reason) {
        PlayerExpCooldownChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerExpCooldownChangeEvent(player, newCooldown, reason);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerExpCooldownChangeEvent(player, newCooldown, reason);
        }
        return floriumEvent;
    }
}
