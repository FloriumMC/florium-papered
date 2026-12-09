package org.bukkit.event.inventory;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockExpEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a player takes items out of a furnace-like block such as a
 * {@link org.bukkit.block.Furnace}, {@link org.bukkit.block.Smoker}, or
 * {@link org.bukkit.block.BlastFurnace}.
 */
public class FurnaceExtractEvent extends BlockExpEvent {

    private Player player;
    private ItemStack itemStack;
    private int itemAmount;

    @ApiStatus.Internal
    public FurnaceExtractEvent(@NotNull Player player, @NotNull Block block, @NotNull ItemStack itemStack, int itemAmount, int exp) {
        super(block, exp);
        this.player = player;
        this.itemStack = itemStack;
        this.itemAmount = itemAmount;
    }

    /**
     * Get the player that triggered the event
     *
     * @return the relevant player
     */
    @NotNull
    public Player getPlayer() {
        return this.player;
    }

    /**
     * Get the Material of the item being retrieved
     *
     * @return the material of the item
     */
    @NotNull
    public Material getItemType() {
        return this.itemStack.getType();
    }

    /**
     * Get the ItemStack of the item triggering the event
     *
     * @return the item stack
     */
    @NotNull
    public ItemStack getItemStack() {
        return this.itemStack.clone();
    }

    /**
     * Get the item count being retrieved
     *
     * @return the amount of the item
     */
    public int getItemAmount() {
        return this.itemAmount;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<FurnaceExtractEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_inventory_FurnaceExtractEvent(@NotNull Player player, @NotNull Block block, @NotNull ItemStack itemStack, int itemAmount, int exp) {
        this.player = null;
        this.itemStack = null;
        this.itemAmount = 0;
        super.floriumInit_org_bukkit_event_block_BlockExpEvent(block, exp);
        this.player = player;
        this.itemStack = itemStack;
        this.itemAmount = itemAmount;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static FurnaceExtractEvent build(@NotNull Player player, @NotNull Block block, @NotNull ItemStack itemStack, int itemAmount, int exp) {
        FurnaceExtractEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new FurnaceExtractEvent(player, block, itemStack, itemAmount, exp);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_inventory_FurnaceExtractEvent(player, block, itemStack, itemAmount, exp);
        }
        return floriumEvent;
    }
}
