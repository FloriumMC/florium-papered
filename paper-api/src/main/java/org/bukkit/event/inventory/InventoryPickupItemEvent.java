package org.bukkit.event.inventory;

import org.bukkit.entity.Item;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a hopper or hopper minecart picks up a dropped item.
 */
public class InventoryPickupItemEvent extends Event implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Inventory inventory;
    private Item item;

    private boolean cancelled;

    @ApiStatus.Internal
    public InventoryPickupItemEvent(@NotNull final Inventory inventory, @NotNull final Item item) {
        this.inventory = inventory;
        this.item = item;
    }

    /**
     * Gets the Inventory that picked up the item
     */
    @NotNull
    public Inventory getInventory() {
        return this.inventory;
    }

    /**
     * Gets the Item entity that was picked up
     */
    @NotNull
    public Item getItem() {
        return this.item;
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
    private static final dev.florium.events.EventInstance<InventoryPickupItemEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_inventory_InventoryPickupItemEvent(@NotNull final Inventory inventory, @NotNull final Item item) {
        this.inventory = null;
        this.item = null;
        this.cancelled = false;
        super.floriumInit();
        this.inventory = inventory;
        this.item = item;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static InventoryPickupItemEvent build(@NotNull final Inventory inventory, @NotNull final Item item) {
        InventoryPickupItemEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new InventoryPickupItemEvent(inventory, item);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_inventory_InventoryPickupItemEvent(inventory, item);
        }
        return floriumEvent;
    }
}
