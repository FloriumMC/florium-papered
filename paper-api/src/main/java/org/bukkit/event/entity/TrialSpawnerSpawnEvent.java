package org.bukkit.event.entity;

import org.bukkit.block.TrialSpawner;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when an entity is spawned into a world by a trial spawner.
 * <p>
 * If this event is cancelled, the entity will not spawn.
 */
public class TrialSpawnerSpawnEvent extends EntitySpawnEvent {

    private TrialSpawner spawner;

    @ApiStatus.Internal
    public TrialSpawnerSpawnEvent(@NotNull final Entity spawnee, @NotNull final TrialSpawner spawner) {
        super(spawnee);
        this.spawner = spawner;
    }

    @NotNull
    public TrialSpawner getTrialSpawner() {
        return this.spawner;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<TrialSpawnerSpawnEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_TrialSpawnerSpawnEvent(@NotNull final Entity spawnee, @NotNull final TrialSpawner spawner) {
        this.spawner = null;
        super.floriumInit_org_bukkit_event_entity_EntitySpawnEvent(spawnee);
        this.spawner = spawner;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static TrialSpawnerSpawnEvent build(@NotNull final Entity spawnee, @NotNull final TrialSpawner spawner) {
        TrialSpawnerSpawnEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new TrialSpawnerSpawnEvent(spawnee, spawner);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_TrialSpawnerSpawnEvent(spawnee, spawner);
        }
        return floriumEvent;
    }
}
