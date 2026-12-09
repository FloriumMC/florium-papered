package io.papermc.paper.event.entity;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class EntityBreakByEntityEvent extends EntityBreakEvent {

    private Entity remover;
    private DamageSource damageSource;

    @ApiStatus.Internal
    public EntityBreakByEntityEvent(final Entity entity, final Entity remover, final DamageSource damageSource, final RemoveCause cause) {
        super(entity, cause);
        this.remover = remover;
        this.damageSource = damageSource;
    }

    /**
     * Gets the entity that removed the entity.
     *
     * @return the entity that removed the entity
     */
    public Entity getRemover() {
        return this.remover;
    }

    /**
     * Gets the {@link DamageSource} that caused the entity to be removed.
     *
     * @return the damage source
     */
    public DamageSource getDamageSource() {
        return this.damageSource;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityBreakByEntityEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_EntityBreakByEntityEvent(final Entity entity, final Entity remover, final DamageSource damageSource, final RemoveCause cause) {
        this.remover = null;
        this.damageSource = null;
        super.floriumInit_io_papermc_paper_event_entity_EntityBreakEvent(entity, cause);
        this.remover = remover;
        this.damageSource = damageSource;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityBreakByEntityEvent build(final Entity entity, final Entity remover, final DamageSource damageSource, final RemoveCause cause) {
        EntityBreakByEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityBreakByEntityEvent(entity, remover, damageSource, cause);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_EntityBreakByEntityEvent(entity, remover, damageSource, cause);
        }
        return floriumEvent;
    }
}
