package com.destroystokyo.paper.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a projectile collides with an entity
 * <p>
 * This event is called <b>before</b> {@link EntityDamageByEntityEvent}, and cancelling it will allow the projectile to continue flying
 *
 * @apiNote Use {@link org.bukkit.event.entity.ProjectileHitEvent} and check if there is a hit entity
 */
public class ProjectileCollideEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    @NotNull private Entity collidedWith;

    private boolean cancelled;

    @ApiStatus.Internal
    public ProjectileCollideEvent(@NotNull Projectile projectile, @NotNull Entity collidedWith) {
        super(projectile);
        this.collidedWith = collidedWith;
    }

    /**
     * Get the projectile that collided
     *
     * @return the projectile that collided
     */
    @NotNull
    public Projectile getEntity() {
        return (Projectile) super.getEntity();
    }

    /**
     * Get the entity the projectile collided with
     *
     * @return the entity collided with
     */
    @NotNull
    public Entity getCollidedWith() {
        return this.collidedWith;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<ProjectileCollideEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_entity_ProjectileCollideEvent(@NotNull Projectile projectile, @NotNull Entity collidedWith) {
        this.collidedWith = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(projectile);
        this.collidedWith = collidedWith;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ProjectileCollideEvent build(@NotNull Projectile projectile, @NotNull Entity collidedWith) {
        ProjectileCollideEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ProjectileCollideEvent(projectile, collidedWith);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_entity_ProjectileCollideEvent(projectile, collidedWith);
        }
        return floriumEvent;
    }
}
