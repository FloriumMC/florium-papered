package org.bukkit.event.player;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an event that is called when a player right clicks an entity.
 *
 * @apiNote this event is no longer called without being a {@link PlayerInteractAtEntityEvent}, it's therefore
 * recommended to listen to that event instead which hold more informations.
 */
@ApiStatus.Obsolete
public class PlayerInteractEntityEvent extends PlayerEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    protected Entity clickedEntity;
    private EquipmentSlot hand;

    private boolean cancelled;

    @ApiStatus.Internal
    public PlayerInteractEntityEvent(@NotNull final Player player, @NotNull final Entity clickedEntity) {
        this(player, clickedEntity, EquipmentSlot.HAND);
    }

    @ApiStatus.Internal
    public PlayerInteractEntityEvent(@NotNull final Player player, @NotNull final Entity clickedEntity, @NotNull final EquipmentSlot hand) {
        super(player);
        this.clickedEntity = clickedEntity;
        this.hand = hand;
    }

    /**
     * Gets the entity that was right-clicked by the player.
     *
     * @return entity right clicked by player
     */
    @NotNull
    public Entity getRightClicked() {
        return this.clickedEntity;
    }

    /**
     * The hand used to perform this interaction.
     *
     * @return the hand used to interact
     */
    @NotNull
    public EquipmentSlot getHand() {
        return this.hand;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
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
    private static final dev.florium.events.EventInstance<PlayerInteractEntityEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerInteractEntityEvent(@NotNull final Player player, @NotNull final Entity clickedEntity) {
        this.clickedEntity = null;
        this.hand = null;
        this.cancelled = false;
        this.floriumInit_org_bukkit_event_player_PlayerInteractEntityEvent(player, clickedEntity, EquipmentSlot.HAND);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerInteractEntityEvent build(@NotNull final Player player, @NotNull final Entity clickedEntity) {
        PlayerInteractEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerInteractEntityEvent(player, clickedEntity);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerInteractEntityEvent(player, clickedEntity);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerInteractEntityEvent(@NotNull final Player player, @NotNull final Entity clickedEntity, @NotNull final EquipmentSlot hand) {
        this.clickedEntity = null;
        this.hand = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.clickedEntity = clickedEntity;
        this.hand = hand;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerInteractEntityEvent build(@NotNull final Player player, @NotNull final Entity clickedEntity, @NotNull final EquipmentSlot hand) {
        PlayerInteractEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerInteractEntityEvent(player, clickedEntity, hand);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerInteractEntityEvent(player, clickedEntity, hand);
        }
        return floriumEvent;
    }
}
