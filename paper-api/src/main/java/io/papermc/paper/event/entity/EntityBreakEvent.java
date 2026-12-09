package io.papermc.paper.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

// todo javadocs
@NullMarked
public class EntityBreakEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private RemoveCause cause;
    private boolean cancelled;

    @ApiStatus.Internal
    public EntityBreakEvent(final Entity entity, final RemoveCause cause) {
        super(entity);
        this.cause = cause;
    }

    /**
     * Gets the cause for the entity's removal.
     *
     * @return the RemoveCause for the entity's removal
     */
    public RemoveCause getCause() {
        return this.cause;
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

    /**
     * An enum to specify the cause of the removal.
     */
    public enum RemoveCause {
        /**
         * Removed by an entity.
         */
        ENTITY,
        /**
         * Removed by an explosion.
         */
        EXPLOSION,
        /**
         * Removed by placing a block on it.
         */
        OBSTRUCTION,
        /**
         * Removed by destroying the block behind it, etc.
         */
        PHYSICS,
        /**
         * Removed by an uncategorised cause.
         */
        DEFAULT,
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityBreakEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_EntityBreakEvent(final Entity entity, final RemoveCause cause) {
        this.cause = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(entity);
        this.cause = cause;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityBreakEvent build(final Entity entity, final RemoveCause cause) {
        EntityBreakEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityBreakEvent(entity, cause);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_EntityBreakEvent(entity, cause);
        }
        return floriumEvent;
    }
}
