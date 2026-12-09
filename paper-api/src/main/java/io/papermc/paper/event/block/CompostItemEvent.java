package io.papermc.paper.event.block;

import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when an item is about to be composted by a hopper.
 * To prevent hoppers from moving items into composters, cancel the {@link InventoryMoveItemEvent}.
 */
@NullMarked
public class CompostItemEvent extends BlockEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private ItemStack item;
    private int raisedLevels;

    @ApiStatus.Internal
    public CompostItemEvent(final Block composter, final ItemStack item, final int raisedLevels) {
        super(composter);
        this.item = item;
        this.raisedLevels = raisedLevels;
    }

    /**
     * Gets the item that was used on the composter.
     *
     * @return the item
     */
    public ItemStack getItem() {
        return this.item;
    }

    /**
     * Gets whether the composter will rise a level.
     *
     * @return {@code true} if successful
     */
    public boolean willRaiseLevel() {
        return this.raisedLevels > 0;
    }

    /**
     * Sets whether the composter will rise a level.
     *
     * @param willRaiseLevel {@code true} if the composter should rise a level
     * @apiNote items can now control how many layers they add on click. Use {@link #setLevelsToRaise(int)}.
     */
    public void setWillRaiseLevel(final boolean willRaiseLevel) {
        this.raisedLevels = willRaiseLevel ? Math.max(1, this.raisedLevels) : 0;
    }

    /**
     * {@return the levels the composter will be raised by}
     */
    public int getLevelsToRaise() {
        return this.raisedLevels;
    }

    /**
     * Configures the levels the composter will be raised by.
     *
     * @param raisedLevels the levels to raise the composter by
     */
    public void setLevelsToRaise(final int raisedLevels) {
        this.raisedLevels = raisedLevels;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }


    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<CompostItemEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_block_CompostItemEvent(final Block composter, final ItemStack item, final int raisedLevels) {
        this.item = null;
        this.raisedLevels = 0;
        super.floriumInit_org_bukkit_event_block_BlockEvent(composter);
        this.item = item;
        this.raisedLevels = raisedLevels;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static CompostItemEvent build(final Block composter, final ItemStack item, final int raisedLevels) {
        CompostItemEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new CompostItemEvent(composter, item, raisedLevels);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_block_CompostItemEvent(composter, item, raisedLevels);
        }
        return floriumEvent;
    }
}
