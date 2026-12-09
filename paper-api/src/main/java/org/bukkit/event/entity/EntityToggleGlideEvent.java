package org.bukkit.event.entity;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Sent when an entity's gliding status is toggled with an Elytra.
 * Examples of when this event would be called:
 * <ul>
 *     <li>Player presses the jump key while in midair and using an Elytra</li>
 *     <li>Player lands on ground while they are gliding (with an Elytra)</li>
 * </ul>
 * This can be visually estimated by the animation in which a player turns horizontal.
 */
public class EntityToggleGlideEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private boolean isGliding;

    private boolean cancelled;

    @ApiStatus.Internal
    public EntityToggleGlideEvent(@NotNull LivingEntity livingEntity, boolean isGliding) {
        super(livingEntity);
        this.isGliding = isGliding;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    /**
     * Returns {@code true} if the entity is now gliding or
     * {@code false} if the entity stops gliding.
     *
     * @return new gliding state
     */
    public boolean isGliding() {
        return this.isGliding;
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
    private static final dev.florium.events.EventInstance<EntityToggleGlideEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_EntityToggleGlideEvent(@NotNull LivingEntity livingEntity, boolean isGliding) {
        this.isGliding = false;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(livingEntity);
        this.isGliding = isGliding;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityToggleGlideEvent build(@NotNull LivingEntity livingEntity, boolean isGliding) {
        EntityToggleGlideEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityToggleGlideEvent(livingEntity, isGliding);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_EntityToggleGlideEvent(livingEntity, isGliding);
        }
        return floriumEvent;
    }
}
