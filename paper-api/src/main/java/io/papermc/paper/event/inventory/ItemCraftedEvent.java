package io.papermc.paper.event.inventory;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when a player picks up a crafted item from the result slot of a crafting grid.
 */
@NullMarked
public class ItemCraftedEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Player player;
    private ItemStack craftedItem;

    @ApiStatus.Internal
    public ItemCraftedEvent(final Player player, final ItemStack craftedItem) {
        this.player = player;
        this.craftedItem = craftedItem;
    }

    /**
     * Gets the player who triggered the event by picking up the crafted item.
     *
     * @return the player
     */
    public Player getPlayer() {
        return this.player;
    }

    /**
     * Gets the item that was crafted and picked up by the player.
     *
     * @return the crafted item
     */
    public ItemStack getCraftedItem() {
        return this.craftedItem.clone();
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<ItemCraftedEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_inventory_ItemCraftedEvent(final Player player, final ItemStack craftedItem) {
        this.player = null;
        this.craftedItem = null;
        super.floriumInit();
        this.player = player;
        this.craftedItem = craftedItem;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ItemCraftedEvent build(final Player player, final ItemStack craftedItem) {
        ItemCraftedEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ItemCraftedEvent(player, craftedItem);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_inventory_ItemCraftedEvent(player, craftedItem);
        }
        return floriumEvent;
    }
}
