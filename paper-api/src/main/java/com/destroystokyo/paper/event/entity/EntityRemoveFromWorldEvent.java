package com.destroystokyo.paper.event.entity;

import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Fired any time an entity is being removed from a world for any reason (including a chunk unloading).
 * Note: The entity is updated prior to this event being called, as such, the entity's world may not be equal to {@link #getWorld()}.
 */
@NullMarked
public class EntityRemoveFromWorldEvent extends EntityEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private World world;

    @ApiStatus.Internal
    public EntityRemoveFromWorldEvent(final Entity entity, final World world) {
        super(entity);
        this.world = world;
    }

    /**
     * @return The world that the entity is being removed from
     */
    public World getWorld() {
        return this.world;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityRemoveFromWorldEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_entity_EntityRemoveFromWorldEvent(final Entity entity, final World world) {
        this.world = null;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(entity);
        this.world = world;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityRemoveFromWorldEvent build(final Entity entity, final World world) {
        EntityRemoveFromWorldEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityRemoveFromWorldEvent(entity, world);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_entity_EntityRemoveFromWorldEvent(entity, world);
        }
        return floriumEvent;
    }
}
