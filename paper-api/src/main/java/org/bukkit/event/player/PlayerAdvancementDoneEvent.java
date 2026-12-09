package org.bukkit.event.player;

import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.Component;

/**
 * Called when a player has completed all criteria in an advancement.
 */
public class PlayerAdvancementDoneEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Advancement advancement;
    private Component message;

    @ApiStatus.Internal
    public PlayerAdvancementDoneEvent(@NotNull Player player, @NotNull Advancement advancement) {
        this(player, advancement, null);
    }

    @ApiStatus.Internal
    public PlayerAdvancementDoneEvent(@NotNull Player player, @NotNull Advancement advancement, @Nullable Component message) {
        super(player);
        this.advancement = advancement;
        this.message = message;
    }

    /**
     * Get the advancement which has been completed.
     *
     * @return completed advancement
     */
    @NotNull
    public Advancement getAdvancement() {
        return this.advancement;
    }

    /**
     * Gets the message to send to all online players.
     * <p>
     * Will be {@code null} if the advancement does not announce to chat, for example if
     * it is a recipe unlock or a root advancement.
     *
     * @return The announcement message, or {@code null}
     */
    @Nullable
    public Component message() {
        return this.message;
    }

    /**
     * Sets the message to send to all online players.
     * <p>
     * If set to {@code null} the message will not be sent.
     *
     * @param message The new message
     */
    public void message(@Nullable Component message) {
        this.message = message;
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
    private static final dev.florium.events.EventInstance<PlayerAdvancementDoneEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerAdvancementDoneEvent(@NotNull Player player, @NotNull Advancement advancement) {
        this.advancement = null;
        this.message = null;
        this.floriumInit_org_bukkit_event_player_PlayerAdvancementDoneEvent(player, advancement, null);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerAdvancementDoneEvent build(@NotNull Player player, @NotNull Advancement advancement) {
        PlayerAdvancementDoneEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerAdvancementDoneEvent(player, advancement);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerAdvancementDoneEvent(player, advancement);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerAdvancementDoneEvent(@NotNull Player player, @NotNull Advancement advancement, @Nullable Component message) {
        this.advancement = null;
        this.message = null;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.advancement = advancement;
        this.message = message;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerAdvancementDoneEvent build(@NotNull Player player, @NotNull Advancement advancement, @Nullable Component message) {
        PlayerAdvancementDoneEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerAdvancementDoneEvent(player, advancement, message);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerAdvancementDoneEvent(player, advancement, message);
        }
        return floriumEvent;
    }
}
