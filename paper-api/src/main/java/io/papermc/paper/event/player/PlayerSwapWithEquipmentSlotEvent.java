package io.papermc.paper.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Triggered when a {@link Player} swaps an item with an equipment slot.
 */
@NullMarked
public class PlayerSwapWithEquipmentSlotEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private ItemStack itemInHand;
    private EquipmentSlot slot;
    private ItemStack itemToSwap;
    private boolean cancelled;

    @ApiStatus.Internal
    public PlayerSwapWithEquipmentSlotEvent(
        final Player player,
        final ItemStack itemInHand,
        final EquipmentSlot slot,
        final ItemStack itemToSwap
    ) {
        super(player);
        this.itemInHand = itemInHand;
        this.slot = slot;
        this.itemToSwap = itemToSwap;
    }

    /**
     * {@return the item in one of the hand slots}
     */
    public ItemStack getItemInHand() {
        return this.itemInHand.clone();
    }

    /**
     * {@return the slot to swap into}
     */
    public EquipmentSlot getSlot() {
        return this.slot;
    }

    /**
     * {@return the item to swap}
     */
    public ItemStack getItemToSwap() {
        return this.itemToSwap.clone();
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(final boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerSwapWithEquipmentSlotEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerSwapWithEquipmentSlotEvent(final Player player, final ItemStack itemInHand, final EquipmentSlot slot, final ItemStack itemToSwap) {
        this.itemInHand = null;
        this.slot = null;
        this.itemToSwap = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.itemInHand = itemInHand;
        this.slot = slot;
        this.itemToSwap = itemToSwap;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerSwapWithEquipmentSlotEvent build(final Player player, final ItemStack itemInHand, final EquipmentSlot slot, final ItemStack itemToSwap) {
        PlayerSwapWithEquipmentSlotEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerSwapWithEquipmentSlotEvent(player, itemInHand, slot, itemToSwap);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerSwapWithEquipmentSlotEvent(player, itemInHand, slot, itemToSwap);
        }
        return floriumEvent;
    }
}
