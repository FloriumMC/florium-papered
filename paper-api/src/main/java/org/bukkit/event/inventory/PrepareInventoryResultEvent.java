package org.bukkit.event.inventory;

import org.bukkit.event.HandlerList;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called when an item is put in a slot and the result is calculated.
 *
 * @apiNote use {@link com.destroystokyo.paper.event.inventory.PrepareResultEvent}
 */
public class PrepareInventoryResultEvent extends InventoryEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private ItemStack result;

    @ApiStatus.Internal
    public PrepareInventoryResultEvent(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        super(inventory);
        this.result = result;
    }

    /**
     * Get result item, may be {@code null}.
     *
     * @return result item
     */
    @Nullable
    public ItemStack getResult() {
        return this.result;
    }

    /**
     * Set result item, may be {@code null}.
     *
     * @param result result item
     */
    public void setResult(@Nullable ItemStack result) {
        this.result = result;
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
    private static final dev.florium.events.EventInstance<PrepareInventoryResultEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_inventory_PrepareInventoryResultEvent(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        this.result = null;
        super.floriumInit_org_bukkit_event_inventory_InventoryEvent(inventory);
        this.result = result;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PrepareInventoryResultEvent build(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        PrepareInventoryResultEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PrepareInventoryResultEvent(inventory, result);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_inventory_PrepareInventoryResultEvent(inventory, result);
        }
        return floriumEvent;
    }
}
