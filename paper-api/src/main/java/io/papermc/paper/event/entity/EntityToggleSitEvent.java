package io.papermc.paper.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Is called when an entity sits down or stands up.
 */
@NullMarked
public class EntityToggleSitEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private boolean isSitting;
    private boolean cancelled;

    @ApiStatus.Internal
    public EntityToggleSitEvent(final Entity entity, final boolean isSitting) {
        super(entity);
        this.isSitting = isSitting;
    }

    /**
     * Gets the new sitting state that the entity will change to.
     *
     * @return If it's going to sit or not.
     */
    public boolean getSittingState() {
        return this.isSitting;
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
    private static final dev.florium.events.EventInstance<EntityToggleSitEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_EntityToggleSitEvent(final Entity entity, final boolean isSitting) {
        this.isSitting = false;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(entity);
        this.isSitting = isSitting;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityToggleSitEvent build(final Entity entity, final boolean isSitting) {
        EntityToggleSitEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityToggleSitEvent(entity, isSitting);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_EntityToggleSitEvent(entity, isSitting);
        }
        return floriumEvent;
    }
}
