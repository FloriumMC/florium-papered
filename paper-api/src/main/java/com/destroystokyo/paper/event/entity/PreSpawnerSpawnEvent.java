package com.destroystokyo.paper.event.entity;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called before an entity is spawned into a world by a spawner.
 * <p>
 * This only includes the spawner's location and not the full BlockState snapshot for performance reasons.
 * If you really need it you have to get the spawner yourself.
 */
@NullMarked
public class PreSpawnerSpawnEvent extends PreCreatureSpawnEvent {

    private Location spawnerLocation;

    @ApiStatus.Internal
    public PreSpawnerSpawnEvent(final Location location, final EntityType type, final Location spawnerLocation) {
        super(location, type, CreatureSpawnEvent.SpawnReason.SPAWNER);
        this.spawnerLocation = spawnerLocation;
    }

    public Location getSpawnerLocation() {
        return this.spawnerLocation.clone();
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PreSpawnerSpawnEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_entity_PreSpawnerSpawnEvent(final Location location, final EntityType type, final Location spawnerLocation) {
        this.spawnerLocation = null;
        super.floriumInit_com_destroystokyo_paper_event_entity_PreCreatureSpawnEvent(location, type, CreatureSpawnEvent.SpawnReason.SPAWNER);
        this.spawnerLocation = spawnerLocation;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PreSpawnerSpawnEvent build(final Location location, final EntityType type, final Location spawnerLocation) {
        PreSpawnerSpawnEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PreSpawnerSpawnEvent(location, type, spawnerLocation);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_entity_PreSpawnerSpawnEvent(location, type, spawnerLocation);
        }
        return floriumEvent;
    }
}
