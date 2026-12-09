package org.bukkit.event.entity;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called when a projectile hits an object
 */
public class ProjectileHitEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Entity hitEntity;
    private Block hitBlock;
    private BlockFace hitFace;

    private boolean cancelled;

    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile) {
        this(projectile, null, null, null);
    }

    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable Entity hitEntity) {
        this(projectile, hitEntity, null, null);
    }

    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable Block hitBlock) {
        this(projectile, null, hitBlock, null);
    }

    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable Entity hitEntity, @Nullable Block hitBlock) {
        this(projectile, hitEntity, hitBlock, null);
    }

    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable Entity hitEntity, @Nullable Block hitBlock, @Nullable BlockFace hitFace) {
        super(projectile);
        this.hitEntity = hitEntity;
        this.hitBlock = hitBlock;
        this.hitFace = hitFace;
    }

    @NotNull
    @Override
    public Projectile getEntity() {
        return (Projectile) this.entity;
    }

    /**
     * Gets the entity that was hit, if it was an entity that was hit.
     *
     * @return hit entity or else {@code null}
     */
    @Nullable
    public Entity getHitEntity() {
        return this.hitEntity;
    }

    /**
     * Gets the block that was hit, if it was a block that was hit.
     *
     * @return hit block or else {@code null}
     */
    @Nullable
    public Block getHitBlock() {
        return this.hitBlock;
    }

    /**
     * Gets the block face that was hit, if it was a block that was hit and the
     * face was provided in the event.
     *
     * @return hit face or else {@code null}
     */
    @Nullable
    public BlockFace getHitBlockFace() {
        return this.hitFace;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    /**
     * Whether to cancel the action that occurs when the projectile hits.
     * <p>
     * In the case of an entity, it will not collide (unless it's a firework,
     * then use {@link FireworkExplodeEvent}).
     * <br>
     * In the case of a block, some blocks (e.g. target block, bell) will not
     * perform the action associated.
     * <p>
     * This does NOT prevent block collisions, and explosions will still occur
     * unless their respective events are cancelled.
     */
    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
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
    private static final dev.florium.events.EventInstance<ProjectileHitEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_ProjectileHitEvent(@NotNull final Projectile projectile) {
        this.hitEntity = null;
        this.hitBlock = null;
        this.hitFace = null;
        this.cancelled = false;
        this.floriumInit_org_bukkit_event_entity_ProjectileHitEvent(projectile, null, null, null);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ProjectileHitEvent build(@NotNull final Projectile projectile) {
        ProjectileHitEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ProjectileHitEvent(projectile);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_ProjectileHitEvent(projectile);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable Entity hitEntity) {
        this.hitEntity = null;
        this.hitBlock = null;
        this.hitFace = null;
        this.cancelled = false;
        this.floriumInit_org_bukkit_event_entity_ProjectileHitEvent(projectile, hitEntity, null, null);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ProjectileHitEvent build(@NotNull final Projectile projectile, @Nullable Entity hitEntity) {
        ProjectileHitEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ProjectileHitEvent(projectile, hitEntity);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_ProjectileHitEvent(projectile, hitEntity);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable Block hitBlock) {
        this.hitEntity = null;
        this.hitBlock = null;
        this.hitFace = null;
        this.cancelled = false;
        this.floriumInit_org_bukkit_event_entity_ProjectileHitEvent(projectile, null, hitBlock, null);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ProjectileHitEvent build(@NotNull final Projectile projectile, @Nullable Block hitBlock) {
        ProjectileHitEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ProjectileHitEvent(projectile, hitBlock);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_ProjectileHitEvent(projectile, hitBlock);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable Entity hitEntity, @Nullable Block hitBlock) {
        this.hitEntity = null;
        this.hitBlock = null;
        this.hitFace = null;
        this.cancelled = false;
        this.floriumInit_org_bukkit_event_entity_ProjectileHitEvent(projectile, hitEntity, hitBlock, null);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ProjectileHitEvent build(@NotNull final Projectile projectile, @Nullable Entity hitEntity, @Nullable Block hitBlock) {
        ProjectileHitEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ProjectileHitEvent(projectile, hitEntity, hitBlock);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_ProjectileHitEvent(projectile, hitEntity, hitBlock);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable Entity hitEntity, @Nullable Block hitBlock, @Nullable BlockFace hitFace) {
        this.hitEntity = null;
        this.hitBlock = null;
        this.hitFace = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(projectile);
        this.hitEntity = hitEntity;
        this.hitBlock = hitBlock;
        this.hitFace = hitFace;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ProjectileHitEvent build(@NotNull final Projectile projectile, @Nullable Entity hitEntity, @Nullable Block hitBlock, @Nullable BlockFace hitFace) {
        ProjectileHitEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ProjectileHitEvent(projectile, hitEntity, hitBlock, hitFace);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_ProjectileHitEvent(projectile, hitEntity, hitBlock, hitFace);
        }
        return floriumEvent;
    }
}
