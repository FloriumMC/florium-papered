package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when an entity stops riding another entity.
 */
public class EntityDismountEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Entity dismounted;
    private boolean isCancellable;

    private boolean cancelled;

    @ApiStatus.Internal
    public EntityDismountEvent(@NotNull Entity entity, @NotNull Entity dismounted) {
        this(entity, dismounted, true);
    }

    @ApiStatus.Internal
    public EntityDismountEvent(@NotNull Entity entity, @NotNull Entity dismounted, boolean isCancellable) {
        super(entity);
        this.dismounted = dismounted;
        this.isCancellable = isCancellable;
    }

    /**
     * Gets the entity which will no longer be ridden.
     *
     * @return dismounted entity
     */
    @NotNull
    public Entity getDismounted() {
        return this.dismounted;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        if (cancel && !this.isCancellable) {
            return;
        }
        this.cancelled = cancel;
    }

    public boolean isCancellable() {
        return this.isCancellable;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityDismountEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_EntityDismountEvent(@NotNull Entity entity, @NotNull Entity dismounted) {
        this.dismounted = null;
        this.isCancellable = false;
        this.cancelled = false;
        this.floriumInit_org_bukkit_event_entity_EntityDismountEvent(entity, dismounted, true);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityDismountEvent build(@NotNull Entity entity, @NotNull Entity dismounted) {
        EntityDismountEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityDismountEvent(entity, dismounted);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_EntityDismountEvent(entity, dismounted);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_EntityDismountEvent(@NotNull Entity entity, @NotNull Entity dismounted, boolean isCancellable) {
        this.dismounted = null;
        this.isCancellable = false;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(entity);
        this.dismounted = dismounted;
        this.isCancellable = isCancellable;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityDismountEvent build(@NotNull Entity entity, @NotNull Entity dismounted, boolean isCancellable) {
        EntityDismountEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityDismountEvent(entity, dismounted, isCancellable);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_EntityDismountEvent(entity, dismounted, isCancellable);
        }
        return floriumEvent;
    }
}
