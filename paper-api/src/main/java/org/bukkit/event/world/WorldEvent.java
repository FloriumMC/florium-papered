package org.bukkit.event.world;

import org.bukkit.World;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;

/**
 * Represents events within a world
 */
public abstract class WorldEvent extends Event {

    protected World world;

    protected WorldEvent(@NotNull final World world) {
        this(world, false);
    }

    protected WorldEvent(@NotNull World world, boolean isAsync) {
        super(isAsync);
        this.world = world;
    }

    /**
     * Gets the world primarily involved with this event
     *
     * @return World which caused this event
     */
    @NotNull
    public World getWorld() {
        return this.world;
    }

    // Florium - reused per thread and active dispatch depth.

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_world_WorldEvent(@NotNull final World world) {
        this.world = null;
        this.floriumInit_org_bukkit_event_world_WorldEvent(world, false);
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_world_WorldEvent(@NotNull World world, boolean isAsync) {
        this.world = null;
        super.floriumInit(isAsync);
        this.world = world;
    }
}
