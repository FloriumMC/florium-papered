package io.papermc.paper.event.entity;

import org.bukkit.entity.Player;
import org.bukkit.entity.SulfurCube;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when a SulfurCube swallows an item.
 * <p>
 * If the ItemStack is modified, the SulfurCube will swallow the new item
 * and not remove the original one from the player's inventory.
 * <p>
 * If the event is cancelled, the SulfurCube will not swallow the item, and
 * it will not be removed from the player's inventory.
 */
@NullMarked
public class SulfurCubeSwallowItemEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Player player;
    private ItemStack oldItem;
    private ItemStack newItem;

    private boolean cancelled;

    @ApiStatus.Internal
    public SulfurCubeSwallowItemEvent(final SulfurCube sulfurCube, final Player player, final ItemStack oldItem, final ItemStack newItem) {
        super(sulfurCube);
        this.player = player;
        this.oldItem = oldItem;
        this.newItem = newItem;
    }

    /**
     * Gets the player interacting with the SulfurCube.
     *
     * @return the player that interacted with the SulfurCube
     */
    public Player getPlayer() {
        return this.player;
    }

    /**
     * Gets the item that is currently swallowed by the SulfurCube.
     *
     * @return an ItemStack for the item currently swallowed
     */
    public ItemStack getOldItem() {
        return this.oldItem.clone();
    }

    /**
     * Gets the item that is being swallowed. Modifying the returned item will
     * have no effect, you must use {@link
     * #setNewItem(org.bukkit.inventory.ItemStack)} instead.
     *
     * @return an ItemStack for the item being swallowed
     */
    public ItemStack getNewItem() {
        return this.newItem.clone();
    }

    /**
     * Set the item being swallowed.
     *
     * @param newItem the item being swallowed
     */
    public void setNewItem(ItemStack newItem) {
        this.newItem = newItem;
    }

    @Override
    public SulfurCube getEntity() {
        return (SulfurCube) super.getEntity();
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<SulfurCubeSwallowItemEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_SulfurCubeSwallowItemEvent(final SulfurCube sulfurCube, final Player player, final ItemStack oldItem, final ItemStack newItem) {
        this.player = null;
        this.oldItem = null;
        this.newItem = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(sulfurCube);
        this.player = player;
        this.oldItem = oldItem;
        this.newItem = newItem;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static SulfurCubeSwallowItemEvent build(final SulfurCube sulfurCube, final Player player, final ItemStack oldItem, final ItemStack newItem) {
        SulfurCubeSwallowItemEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new SulfurCubeSwallowItemEvent(sulfurCube, player, oldItem, newItem);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_SulfurCubeSwallowItemEvent(sulfurCube, player, oldItem, newItem);
        }
        return floriumEvent;
    }
}
