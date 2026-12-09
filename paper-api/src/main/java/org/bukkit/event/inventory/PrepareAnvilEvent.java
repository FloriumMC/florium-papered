package org.bukkit.event.inventory;

import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called when an item is put in a slot for repair by an anvil.
 */
public class PrepareAnvilEvent extends com.destroystokyo.paper.event.inventory.PrepareResultEvent {

    @ApiStatus.Internal
    public PrepareAnvilEvent(@NotNull AnvilView inventory, @Nullable ItemStack result) {
        super(inventory, result);
    }

    @NotNull
    @Override
    public AnvilInventory getInventory() {
        return (AnvilInventory) super.getInventory();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Note: by default custom recipes in anvil are disabled
     * you should define a repair cost on the anvil inventory
     * greater or equals to zero in order to allow that.
     */
    public void setResult(@Nullable ItemStack result) {
        super.setResult(result);
    }

    @NotNull
    @Override
    public AnvilView getView() {
        return (AnvilView) super.getView();
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PrepareAnvilEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_inventory_PrepareAnvilEvent(@NotNull AnvilView inventory, @Nullable ItemStack result) {
        super.floriumInit_com_destroystokyo_paper_event_inventory_PrepareResultEvent(inventory, result);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PrepareAnvilEvent build(@NotNull AnvilView inventory, @Nullable ItemStack result) {
        PrepareAnvilEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PrepareAnvilEvent(inventory, result);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_inventory_PrepareAnvilEvent(inventory, result);
        }
        return floriumEvent;
    }
}
