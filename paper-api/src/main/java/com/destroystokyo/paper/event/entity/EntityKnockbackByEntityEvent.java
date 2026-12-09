package com.destroystokyo.paper.event.entity;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Fired when an Entity is knocked back by the hit of another Entity. The acceleration
 * vector can be modified. If this event is cancelled, the entity is not knocked back.
 */
@NullMarked
public class EntityKnockbackByEntityEvent extends EntityPushedByEntityAttackEvent {

    private float knockbackStrength;

    @ApiStatus.Internal
    public EntityKnockbackByEntityEvent(final LivingEntity entity, final Entity hitBy, final EntityKnockbackEvent.Cause cause, final float knockbackStrength, final Vector knockback) {
        super(entity, cause, hitBy, knockback);
        this.knockbackStrength = knockbackStrength;
    }

    /**
     * @return the entity which was knocked back
     */
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity) super.getEntity();
    }

    /**
     * @return the original knockback strength.
     * @apiNote this value doesn't necessarily relate to {@link #getKnockback()}.
     */
    @ApiStatus.Obsolete(since = "1.20.6")
    public float getKnockbackStrength() {
        return this.knockbackStrength;
    }

    /**
     * Gets the causing entity. Same as {@link #getPushedBy()}.
     *
     * @return the Entity which hit
     */
    public Entity getHitBy() {
        return super.getPushedBy();
    }


    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityKnockbackByEntityEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_entity_EntityKnockbackByEntityEvent(final LivingEntity entity, final Entity hitBy, final EntityKnockbackEvent.Cause cause, final float knockbackStrength, final Vector knockback) {
        this.knockbackStrength = 0;
        super.floriumInit_io_papermc_paper_event_entity_EntityPushedByEntityAttackEvent(entity, cause, hitBy, knockback);
        this.knockbackStrength = knockbackStrength;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityKnockbackByEntityEvent build(final LivingEntity entity, final Entity hitBy, final EntityKnockbackEvent.Cause cause, final float knockbackStrength, final Vector knockback) {
        EntityKnockbackByEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityKnockbackByEntityEvent(entity, hitBy, cause, knockbackStrength, knockback);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_entity_EntityKnockbackByEntityEvent(entity, hitBy, cause, knockbackStrength, knockback);
        }
        return floriumEvent;
    }
}
