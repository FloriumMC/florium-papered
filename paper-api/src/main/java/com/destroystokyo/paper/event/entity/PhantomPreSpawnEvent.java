package com.destroystokyo.paper.event.entity;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when a phantom is spawned for an exhausted player
 */
@NullMarked
public class PhantomPreSpawnEvent extends PreCreatureSpawnEvent {

    private Entity entity;

    @ApiStatus.Internal
    public PhantomPreSpawnEvent(final Location location, final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        super(location, EntityType.PHANTOM, reason);
        this.entity = entity;
    }

    /**
     * Get the entity this phantom is spawning for
     *
     * @return the Entity
     */
    public Entity getSpawningEntity() {
        return this.entity;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PhantomPreSpawnEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_entity_PhantomPreSpawnEvent(final Location location, final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        this.entity = null;
        super.floriumInit_com_destroystokyo_paper_event_entity_PreCreatureSpawnEvent(location, EntityType.PHANTOM, reason);
        this.entity = entity;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PhantomPreSpawnEvent build(final Location location, final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        PhantomPreSpawnEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PhantomPreSpawnEvent(location, entity, reason);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_entity_PhantomPreSpawnEvent(location, entity, reason);
        }
        return floriumEvent;
    }
}
