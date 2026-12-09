package org.bukkit.event.hanging;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Triggered when a hanging entity is removed by an entity
 */
@NullMarked
public class HangingBreakByEntityEvent extends HangingBreakEvent {

    private Entity remover;
    private DamageSource damageSource;

    @ApiStatus.Internal
    public HangingBreakByEntityEvent(final Hanging hanging, final Entity remover, final DamageSource damageSource) {
        this(hanging, remover, damageSource, HangingBreakEvent.RemoveCause.ENTITY);
    }

    @ApiStatus.Internal
    public HangingBreakByEntityEvent(final Hanging hanging, final Entity remover, final DamageSource damageSource, final HangingBreakEvent.RemoveCause cause) {
        super(hanging, cause);
        this.remover = remover;
        this.damageSource = damageSource;
    }

    /**
     * Gets the entity that removed the hanging entity.
     *
     * @return the entity that removed the hanging entity
     */
    public Entity getRemover() {
        return this.remover;
    }

    /**
     * Gets the {@link DamageSource} that caused the hanging entity to be removed.
     *
     * @return the damage source
     */
    public DamageSource getDamageSource() {
        return this.damageSource;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<HangingBreakByEntityEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_hanging_HangingBreakByEntityEvent(final Hanging hanging, final Entity remover, final DamageSource damageSource) {
        this.remover = null;
        this.damageSource = null;
        this.floriumInit_org_bukkit_event_hanging_HangingBreakByEntityEvent(hanging, remover, damageSource, HangingBreakEvent.RemoveCause.ENTITY);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static HangingBreakByEntityEvent build(final Hanging hanging, final Entity remover, final DamageSource damageSource) {
        HangingBreakByEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new HangingBreakByEntityEvent(hanging, remover, damageSource);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_hanging_HangingBreakByEntityEvent(hanging, remover, damageSource);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_hanging_HangingBreakByEntityEvent(final Hanging hanging, final Entity remover, final DamageSource damageSource, final HangingBreakEvent.RemoveCause cause) {
        this.remover = null;
        this.damageSource = null;
        super.floriumInit_org_bukkit_event_hanging_HangingBreakEvent(hanging, cause);
        this.remover = remover;
        this.damageSource = damageSource;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static HangingBreakByEntityEvent build(final Hanging hanging, final Entity remover, final DamageSource damageSource, final HangingBreakEvent.RemoveCause cause) {
        HangingBreakByEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new HangingBreakByEntityEvent(hanging, remover, damageSource, cause);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_hanging_HangingBreakByEntityEvent(hanging, remover, damageSource, cause);
        }
        return floriumEvent;
    }
}
