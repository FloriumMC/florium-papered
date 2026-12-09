package io.papermc.paper.event.entity;

import io.papermc.paper.event.block.CompostItemEvent;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when an item is about to be composted by an entity.
 */
@NullMarked
public class EntityCompostItemEvent extends CompostItemEvent implements Cancellable {

    private Entity entity;
    private boolean cancelled;

    @ApiStatus.Internal
    public EntityCompostItemEvent(final Entity entity, final Block composter, final ItemStack item, final int raisedLevels) {
        super(composter, item, raisedLevels);
        this.entity = entity;
    }

    /**
     * Gets the entity that interacted with the composter.
     *
     * @return the entity that composted an item.
     */
    public Entity getEntity() {
        return this.entity;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }


    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityCompostItemEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_EntityCompostItemEvent(final Entity entity, final Block composter, final ItemStack item, final int raisedLevels) {
        this.entity = null;
        this.cancelled = false;
        super.floriumInit_io_papermc_paper_event_block_CompostItemEvent(composter, item, raisedLevels);
        this.entity = entity;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityCompostItemEvent build(final Entity entity, final Block composter, final ItemStack item, final int raisedLevels) {
        EntityCompostItemEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityCompostItemEvent(entity, composter, item, raisedLevels);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_EntityCompostItemEvent(entity, composter, item, raisedLevels);
        }
        return floriumEvent;
    }
}
