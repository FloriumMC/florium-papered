package com.destroystokyo.paper.event.entity;

import io.papermc.paper.event.entity.EntityIgniteEvent;
import org.bukkit.entity.Creeper;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when a Creeper is ignited either by a
 * flint and steel, {@link Creeper#ignite()} or
 * {@link Creeper#setIgnited(boolean)}.
 */
@NullMarked
public class CreeperIgniteEvent extends EntityIgniteEvent {

    private boolean ignited;

    @ApiStatus.Internal
    public CreeperIgniteEvent(final Creeper creeper, final boolean ignited) {
        super(creeper, creeper.getMaxFuseTicks());
        this.ignited = ignited;
    }

    @Override
    public Creeper getEntity() {
        return (Creeper) super.getEntity();
    }

    public boolean isIgnited() {
        return this.ignited;
    }

    public void setIgnited(final boolean ignited) {
        this.ignited = ignited;
    }

    @Override
    public @Positive int getFuseTime() {
        return this.getEntity().getMaxFuseTicks();
    }

    @Override
    public void setFuseTime(final @Positive int ticks) {
        this.getEntity().setMaxFuseTicks(ticks);
    }

    @Override
    public boolean isCancelled() {
        return super.isCancelled();
    }

    @Override
    public void setCancelled(final boolean cancel) {
        super.setCancelled(cancel);
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<CreeperIgniteEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_entity_CreeperIgniteEvent(final Creeper creeper, final boolean ignited) {
        this.ignited = false;
        super.floriumInit_io_papermc_paper_event_entity_EntityIgniteEvent(creeper, creeper.getMaxFuseTicks());
        this.ignited = ignited;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static CreeperIgniteEvent build(final Creeper creeper, final boolean ignited) {
        CreeperIgniteEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new CreeperIgniteEvent(creeper, ignited);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_entity_CreeperIgniteEvent(creeper, ignited);
        }
        return floriumEvent;
    }
}
