package com.destroystokyo.paper.event.entity;

import org.bukkit.entity.AbstractCubeMob;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Fired when a Slime decides to change direction to target a LivingEntity.
 * <p>
 * This event does not fire for the entity's actual movement. Only when it
 * is choosing to start moving.
 */
@NullMarked
public class SlimeTargetLivingEntityEvent extends SlimePathfindEvent {

    private LivingEntity target;

    @ApiStatus.Internal
    public SlimeTargetLivingEntityEvent(final AbstractCubeMob cubeMob, final LivingEntity target) {
        super(cubeMob);
        this.target = target;
    }

    /**
     * Get the targeted entity
     *
     * @return Targeted entity
     */
    public LivingEntity getTarget() {
        return this.target;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<SlimeTargetLivingEntityEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_entity_SlimeTargetLivingEntityEvent(final AbstractCubeMob cubeMob, final LivingEntity target) {
        this.target = null;
        super.floriumInit_com_destroystokyo_paper_event_entity_SlimePathfindEvent(cubeMob);
        this.target = target;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static SlimeTargetLivingEntityEvent build(final AbstractCubeMob cubeMob, final LivingEntity target) {
        SlimeTargetLivingEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new SlimeTargetLivingEntityEvent(cubeMob, target);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_entity_SlimeTargetLivingEntityEvent(cubeMob, target);
        }
        return floriumEvent;
    }
}
