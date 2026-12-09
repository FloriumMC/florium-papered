package com.destroystokyo.paper.event.entity;

import org.bukkit.entity.AbstractCubeMob;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Fired when a Slime decides to start jumping while swimming in water/lava.
 * <p>
 * This event does not fire for the entity's actual movement. Only when it
 * is choosing to start jumping.
 */
@NullMarked
public class SlimeSwimEvent extends SlimeWanderEvent {

    @ApiStatus.Internal
    public SlimeSwimEvent(final AbstractCubeMob cubeMob) {
        super(cubeMob);
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<SlimeSwimEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_entity_SlimeSwimEvent(final AbstractCubeMob cubeMob) {
        super.floriumInit_com_destroystokyo_paper_event_entity_SlimeWanderEvent(cubeMob);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static SlimeSwimEvent build(final AbstractCubeMob cubeMob) {
        SlimeSwimEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new SlimeSwimEvent(cubeMob);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_entity_SlimeSwimEvent(cubeMob);
        }
        return floriumEvent;
    }
}
