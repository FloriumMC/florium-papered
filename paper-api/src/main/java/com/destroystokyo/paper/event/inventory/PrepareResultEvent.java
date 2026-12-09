package com.destroystokyo.paper.event.inventory;

import org.bukkit.event.inventory.PrepareInventoryResultEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Called when an item is put in an inventory containing a result slot
 */
@NullMarked
public class PrepareResultEvent extends PrepareInventoryResultEvent {

    // HandlerList on PrepareInventoryResultEvent to ensure api compat

    @ApiStatus.Internal
    public PrepareResultEvent(final InventoryView inventory, final @Nullable ItemStack result) {
        super(inventory, result);
    }

    /**
     * Get result item, may be {@code null}.
     *
     * @return result item
     */
    @Override
    public @Nullable ItemStack getResult() {
        return super.getResult();
    }

    /**
     * Set result item, may be {@code null}.
     *
     * @param result result item
     */
    @Override
    public void setResult(final @Nullable ItemStack result) {
        super.setResult(result);
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PrepareResultEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_inventory_PrepareResultEvent(final InventoryView inventory, @Nullable final ItemStack result) {
        super.floriumInit_org_bukkit_event_inventory_PrepareInventoryResultEvent(inventory, result);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PrepareResultEvent build(final InventoryView inventory, @Nullable final ItemStack result) {
        PrepareResultEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PrepareResultEvent(inventory, result);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_inventory_PrepareResultEvent(inventory, result);
        }
        return floriumEvent;
    }
}
