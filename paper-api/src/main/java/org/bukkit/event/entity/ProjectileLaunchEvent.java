package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a projectile is launched.
 */
public class ProjectileLaunchEvent extends EntitySpawnEvent implements Cancellable {

    private boolean cancelled;

    @ApiStatus.Internal
    public ProjectileLaunchEvent(@NotNull Entity entity) {
        super(entity);
    }

    @NotNull
    @Override
    public Projectile getEntity() {
        return (Projectile) this.entity;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<ProjectileLaunchEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_ProjectileLaunchEvent(@NotNull Entity entity) {
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntitySpawnEvent(entity);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ProjectileLaunchEvent build(@NotNull Entity entity) {
        ProjectileLaunchEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ProjectileLaunchEvent(entity);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_ProjectileLaunchEvent(entity);
        }
        return floriumEvent;
    }
}
