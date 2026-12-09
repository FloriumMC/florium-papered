package com.destroystokyo.paper.event.inventory;

import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called when an item is put in a slot for grinding in a Grindstone
 *
 * @apiNote use {@link org.bukkit.event.inventory.PrepareGrindstoneEvent}
 */
public class PrepareGrindstoneEvent extends PrepareResultEvent {

    @ApiStatus.Internal
    public PrepareGrindstoneEvent(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        super(inventory, result);
    }

    @NotNull
    @Override
    public GrindstoneInventory getInventory() {
        return (GrindstoneInventory) super.getInventory();
    }


    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PrepareGrindstoneEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_inventory_PrepareGrindstoneEvent(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        super.floriumInit_com_destroystokyo_paper_event_inventory_PrepareResultEvent(inventory, result);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PrepareGrindstoneEvent build(@NotNull InventoryView inventory, @Nullable ItemStack result) {
        PrepareGrindstoneEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PrepareGrindstoneEvent(inventory, result);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_inventory_PrepareGrindstoneEvent(inventory, result);
        }
        return floriumEvent;
    }
}
