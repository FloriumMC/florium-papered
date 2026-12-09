package io.papermc.paper.event.world.border;

import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.event.world.WorldEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class WorldBorderEvent extends WorldEvent {

    protected WorldBorder worldBorder;

    @ApiStatus.Internal
    protected WorldBorderEvent(final World world, final WorldBorder worldBorder) {
        super(world);
        this.worldBorder = worldBorder;
    }

    public WorldBorder getWorldBorder() {
        return this.worldBorder;
    }

    // Florium - reused per thread and active dispatch depth.

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_world_border_WorldBorderEvent(final World world, final WorldBorder worldBorder) {
        this.worldBorder = null;
        super.floriumInit_org_bukkit_event_world_WorldEvent(world);
        this.worldBorder = worldBorder;
    }
}
