package org.bukkit.event.inventory;

import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.InventoryBlockStartEvent;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when any of the furnace-like blocks start smelting.
 * <p>
 * Furnace-like blocks are {@link org.bukkit.block.Furnace},
 * {@link org.bukkit.block.Smoker}, and {@link org.bukkit.block.BlastFurnace}.
 */
public class FurnaceStartSmeltEvent extends InventoryBlockStartEvent {

    private CookingRecipe<?> recipe;
    private int totalCookTime;

    @ApiStatus.Internal
    public FurnaceStartSmeltEvent(@NotNull final Block furnace, @NotNull ItemStack source, @NotNull final CookingRecipe<?> recipe) {
        this(furnace, source, recipe, recipe.getCookingTime());
    }

    @ApiStatus.Internal
    public FurnaceStartSmeltEvent(final @NotNull Block furnace, final @NotNull ItemStack source, final @NotNull CookingRecipe<?> recipe, final int cookingTime) {
        super(furnace, source);
        this.recipe = recipe;
        this.totalCookTime = cookingTime;
    }

    /**
     * Gets the FurnaceRecipe associated with this event
     *
     * @return the FurnaceRecipe being cooked
     */
    @NotNull
    public CookingRecipe<?> getRecipe() {
        return this.recipe;
    }

    /**
     * Gets the total cook time associated with this event
     *
     * @return the total cook time
     */
    public int getTotalCookTime() {
        return this.totalCookTime;
    }

    /**
     * Sets the total cook time for this event
     *
     * @param cookTime the new total cook time
     */
    public void setTotalCookTime(int cookTime) {
        this.totalCookTime = cookTime;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<FurnaceStartSmeltEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_inventory_FurnaceStartSmeltEvent(@NotNull final Block furnace, @NotNull ItemStack source, @NotNull final CookingRecipe<?> recipe) {
        this.recipe = null;
        this.totalCookTime = 0;
        this.floriumInit_org_bukkit_event_inventory_FurnaceStartSmeltEvent(furnace, source, recipe, recipe.getCookingTime());
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static FurnaceStartSmeltEvent build(@NotNull final Block furnace, @NotNull ItemStack source, @NotNull final CookingRecipe<?> recipe) {
        FurnaceStartSmeltEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new FurnaceStartSmeltEvent(furnace, source, recipe);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_inventory_FurnaceStartSmeltEvent(furnace, source, recipe);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_inventory_FurnaceStartSmeltEvent(@NotNull final Block furnace, @NotNull final ItemStack source, @NotNull final CookingRecipe<?> recipe, final int cookingTime) {
        this.recipe = null;
        this.totalCookTime = 0;
        super.floriumInit_org_bukkit_event_block_InventoryBlockStartEvent(furnace, source);
        this.recipe = recipe;
        this.totalCookTime = cookingTime;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static FurnaceStartSmeltEvent build(@NotNull final Block furnace, @NotNull final ItemStack source, @NotNull final CookingRecipe<?> recipe, final int cookingTime) {
        FurnaceStartSmeltEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new FurnaceStartSmeltEvent(furnace, source, recipe, cookingTime);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_inventory_FurnaceStartSmeltEvent(furnace, source, recipe, cookingTime);
        }
        return floriumEvent;
    }
}
