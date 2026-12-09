package org.bukkit.event.player;

import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player takes action on a resource pack request.
 *
 * @see Player#setResourcePack(String, String)
 * @see Player#setResourcePack(String, String, boolean)
 */
public class PlayerResourcePackStatusEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private UUID id;
    private Status status;

    @ApiStatus.Internal
    public PlayerResourcePackStatusEvent(@NotNull final Player player, @NotNull UUID id, @NotNull Status resourcePackStatus) {
        super(player);
        this.id = id;
        this.status = resourcePackStatus;
    }

    /**
     * Gets the unique ID of this pack.
     *
     * @return unique resource pack ID.
     */
    @NotNull
    public UUID getID() {
        return this.id;
    }

    /**
     * Gets the status of this pack.
     *
     * @return the current status
     */
    @NotNull
    public Status getStatus() {
        return this.status;
    }

    /**
     * @apiNote This is no longer sent from the client and will always be null
     */
    @Contract("-> null")
    public String getHash() {
        return null;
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

    /**
     * Status of the resource pack.
     */
    public enum Status {

        /**
         * The resource pack has been successfully downloaded and applied to the
         * client.
         */
        SUCCESSFULLY_LOADED,
        /**
         * The client refused to accept the resource pack.
         */
        DECLINED,
        /**
         * The client accepted the pack, but download failed.
         */
        FAILED_DOWNLOAD,
        /**
         * The client accepted the pack and is beginning a download of it.
         */
        ACCEPTED,
        /**
         * The client successfully downloaded the pack.
         */
        DOWNLOADED,
        /**
         * The pack URL was invalid.
         */
        INVALID_URL,
        /**
         * The client was unable to reload the pack.
         */
        FAILED_RELOAD,
        /**
         * The pack was discarded by the client.
         */
        DISCARDED
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerResourcePackStatusEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerResourcePackStatusEvent(@NotNull final Player player, @NotNull UUID id, @NotNull Status resourcePackStatus) {
        this.id = null;
        this.status = null;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.id = id;
        this.status = resourcePackStatus;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerResourcePackStatusEvent build(@NotNull final Player player, @NotNull UUID id, @NotNull Status resourcePackStatus) {
        PlayerResourcePackStatusEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerResourcePackStatusEvent(player, id, resourcePackStatus);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerResourcePackStatusEvent(player, id, resourcePackStatus);
        }
        return floriumEvent;
    }
}
