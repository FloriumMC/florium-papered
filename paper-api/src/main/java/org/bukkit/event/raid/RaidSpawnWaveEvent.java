package org.bukkit.event.raid;

import java.util.Collections;
import java.util.List;
import org.bukkit.Raid;
import org.bukkit.World;
import org.bukkit.entity.Raider;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

/**
 * Called when a raid wave spawns.
 */
public class RaidSpawnWaveEvent extends RaidEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private List<Raider> raiders;
    private Raider leader;

    @ApiStatus.Internal
    public RaidSpawnWaveEvent(@NotNull Raid raid, @NotNull World world, @NotNull Raider leader, @NotNull List<Raider> raiders) {
        super(raid, world);
        this.raiders = raiders;
        this.leader = leader;
    }

    /**
     * Returns all {@link Raider} that spawned in this wave.
     *
     * @return an immutable list of raiders
     */
    @NotNull
    public @Unmodifiable List<Raider> getRaiders() {
        return Collections.unmodifiableList(this.raiders);
    }

    /**
     * Returns the patrol leader.
     *
     * @return {@link Raider}
     */
    @NotNull
    public Raider getPatrolLeader() {
        return this.leader;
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
    private static final dev.florium.events.EventInstance<RaidSpawnWaveEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_raid_RaidSpawnWaveEvent(@NotNull Raid raid, @NotNull World world, @NotNull Raider leader, @NotNull List<Raider> raiders) {
        this.raiders = null;
        this.leader = null;
        super.floriumInit_org_bukkit_event_raid_RaidEvent(raid, world);
        this.raiders = raiders;
        this.leader = leader;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static RaidSpawnWaveEvent build(@NotNull Raid raid, @NotNull World world, @NotNull Raider leader, @NotNull List<Raider> raiders) {
        RaidSpawnWaveEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new RaidSpawnWaveEvent(raid, world, leader, raiders);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_raid_RaidSpawnWaveEvent(raid, world, leader, raiders);
        }
        return floriumEvent;
    }
}
