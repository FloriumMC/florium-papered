package io.papermc.paper.event.entity;

import org.bukkit.block.Container;
import org.bukkit.entity.CopperGolem;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when an item-transporting entity (ex a {@link CopperGolem})
 * is inspecting a destination {@link Container} to decide if the item it is holding
 * belongs in said container.
 * <br>
 * This gives plugin developers an opportunity to
 * override the {@link CopperGolem}'s sorting behavior.
 * <br>
 * <b>Note:</b> This event can be called twice during a single
 * "interaction", once before the container is opened, and again before items are
 * added and the container is closed.
 */
@NullMarked
public class ItemTransportingEntitySortEvent extends EntityEvent {
    protected static final HandlerList HANDLER_LIST = new HandlerList();

    private ItemStack itemStack;
    private Inventory containerInventory;
    private Result result;

    @ApiStatus.Internal
    public ItemTransportingEntitySortEvent(
        final Entity entity,
        final ItemStack itemStack,
        final Inventory containerInventory
    ) {
        super(entity);
        this.containerInventory = containerInventory;
        this.itemStack = itemStack;
        this.result = Result.DEFAULT;
    }

    /**
     * Sets the sorting decision for the held item and the inspected container.
     * <ul>
     *   <li>{@link Result#ALLOW}: the item belongs in the container.</li>
     *   <li>{@link Result#DENY}: the item does not belong in the container.</li>
     *   <li>{@link Result#DEFAULT}: use the vanilla sorting logic.</li>
     * </ul>
     *
     * @param result the sorting decision
     * @see Result
     */
    public void setResult(final Result result) {
        this.result = result;
    }

    /**
     * Gets the current sorting decision. Starts as {@link Result#DEFAULT}
     * and may have been modified by other plugins.
     *
     * @return the current sorting decision
     * @see #setResult(Result)
     */
    public Result getResult() {
        return this.result;
    }

    /**
     * Gets the inventory of the container the entity is comparing
     * against the held item.
     *
     * @return the inventory of the potential destination container
     */
    public Inventory getContainerInventory() {
        return this.containerInventory;
    }

    /**
     * Clone of the ItemStack held by the entity that is being compared
     * against the container.
     *
     * @return The held ItemStack
     */
    public ItemStack getItemStack() {
        return this.itemStack.clone();
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<ItemTransportingEntitySortEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_ItemTransportingEntitySortEvent(final Entity entity, final ItemStack itemStack, final Inventory containerInventory) {
        this.itemStack = null;
        this.containerInventory = null;
        this.result = null;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(entity);
        this.containerInventory = containerInventory;
        this.itemStack = itemStack;
        this.result = Result.DEFAULT;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ItemTransportingEntitySortEvent build(final Entity entity, final ItemStack itemStack, final Inventory containerInventory) {
        ItemTransportingEntitySortEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ItemTransportingEntitySortEvent(entity, itemStack, containerInventory);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_ItemTransportingEntitySortEvent(entity, itemStack, containerInventory);
        }
        return floriumEvent;
    }
}
