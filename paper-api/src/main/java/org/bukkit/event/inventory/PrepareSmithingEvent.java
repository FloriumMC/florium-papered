package org.bukkit.event.inventory;

import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SmithingInventory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called when an item is put in a slot for upgrade by a Smithing Table.
 */
public class PrepareSmithingEvent extends com.destroystokyo.paper.event.inventory.PrepareResultEvent {

    @ApiStatus.Internal
    public PrepareSmithingEvent(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        super(inventory, result);
    }

    @NotNull
    @Override
    public SmithingInventory getInventory() {
        return (SmithingInventory) super.getInventory();
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PrepareSmithingEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_inventory_PrepareSmithingEvent(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        super.floriumInit_com_destroystokyo_paper_event_inventory_PrepareResultEvent(inventory, result);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PrepareSmithingEvent build(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        PrepareSmithingEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PrepareSmithingEvent(inventory, result);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_inventory_PrepareSmithingEvent(inventory, result);
        }
        return floriumEvent;
    }
}
