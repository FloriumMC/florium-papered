package org.bukkit.event.world;

import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when the time skips in a world.
 * <p>
 * If the event is cancelled the time will not change.
 *
 * @see ClockTimeSkipEvent for changing of clocks that affect all worlds
 */
public class TimeSkipEvent extends ClockTimeSkipEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private World world;

    @ApiStatus.Internal
    public TimeSkipEvent(@NotNull World world, @NotNull SkipReason skipReason, long skipAmount) {
        super(skipReason, skipAmount);
        this.world = world;
    }

    /**
     * Returns the world that time is skipped in.
     *
     * @return world that time is skipped in
     */
    @NotNull
    public World getWorld() {
        return world;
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
    private static final dev.florium.events.EventInstance<TimeSkipEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_world_TimeSkipEvent(@NotNull World world, @NotNull SkipReason skipReason, long skipAmount) {
        this.world = null;
        super.floriumInit_org_bukkit_event_world_ClockTimeSkipEvent(skipReason, skipAmount);
        this.world = world;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static TimeSkipEvent build(@NotNull World world, @NotNull SkipReason skipReason, long skipAmount) {
        TimeSkipEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new TimeSkipEvent(world, skipReason, skipAmount);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_world_TimeSkipEvent(world, skipReason, skipAmount);
        }
        return floriumEvent;
    }
}
