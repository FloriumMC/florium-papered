package org.bukkit.event.entity;

import org.bukkit.entity.AbstractCubeMob;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a Slime splits into smaller Slimes upon death
 */
public class SlimeSplitEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private int count;
    private boolean cancelled;

    @ApiStatus.Internal
    public SlimeSplitEvent(@NotNull final AbstractCubeMob cubeMob, final int count) {
        super(cubeMob);
        this.count = count;
    }

    @NotNull
    @Override
    public AbstractCubeMob getEntity() {
        return (AbstractCubeMob) this.entity;
    }

    /**
     * Gets the amount of smaller slimes to spawn
     *
     * @return the amount of slimes to spawn
     */
    public int getCount() {
        return this.count;
    }

    /**
     * Sets how many smaller slimes will spawn on the split
     *
     * @param count the amount of slimes to spawn
     */
    public void setCount(int count) {
        this.count = count;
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
    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<SlimeSplitEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_SlimeSplitEvent(@NotNull final AbstractCubeMob cubeMob, final int count) {
        this.count = 0;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(cubeMob);
        this.count = count;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static SlimeSplitEvent build(@NotNull final AbstractCubeMob cubeMob, final int count) {
        SlimeSplitEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new SlimeSplitEvent(cubeMob, count);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_SlimeSplitEvent(cubeMob, count);
        }
        return floriumEvent;
    }
}
