package org.bukkit.event.vehicle;

import org.bukkit.block.Block;
import org.bukkit.entity.Vehicle;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Raised when a vehicle collides with a block.
 */
public class VehicleBlockCollisionEvent extends VehicleCollisionEvent {

    private Block block;
    private Vector velocity;

    @ApiStatus.Internal
    public VehicleBlockCollisionEvent(@NotNull final Vehicle vehicle, @NotNull final Block block) {
        this(vehicle, block, vehicle.getVelocity());
    }

    @ApiStatus.Internal
    public VehicleBlockCollisionEvent(@NotNull final Vehicle vehicle, @NotNull final Block block, @NotNull final Vector velocity) {
        super(vehicle);
        this.block = block;
        this.velocity = velocity;
    }

    /**
     * Gets the block the vehicle collided with
     *
     * @return the block the vehicle collided with
     */
    @NotNull
    public Block getBlock() {
        return this.block;
    }

    /**
     * Gets velocity at which the vehicle collided with the block
     *
     * @return pre-collision moving velocity
     */
    @NotNull
    public Vector getVelocity() {
        return this.velocity.clone();
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<VehicleBlockCollisionEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_vehicle_VehicleBlockCollisionEvent(@NotNull final Vehicle vehicle, @NotNull final Block block) {
        this.block = null;
        this.velocity = null;
        this.floriumInit_org_bukkit_event_vehicle_VehicleBlockCollisionEvent(vehicle, block, vehicle.getVelocity());
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static VehicleBlockCollisionEvent build(@NotNull final Vehicle vehicle, @NotNull final Block block) {
        VehicleBlockCollisionEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new VehicleBlockCollisionEvent(vehicle, block);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_vehicle_VehicleBlockCollisionEvent(vehicle, block);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_vehicle_VehicleBlockCollisionEvent(@NotNull final Vehicle vehicle, @NotNull final Block block, @NotNull final Vector velocity) {
        this.block = null;
        this.velocity = null;
        super.floriumInit_org_bukkit_event_vehicle_VehicleCollisionEvent(vehicle);
        this.block = block;
        this.velocity = velocity;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static VehicleBlockCollisionEvent build(@NotNull final Vehicle vehicle, @NotNull final Block block, @NotNull final Vector velocity) {
        VehicleBlockCollisionEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new VehicleBlockCollisionEvent(vehicle, block, velocity);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_vehicle_VehicleBlockCollisionEvent(vehicle, block, velocity);
        }
        return floriumEvent;
    }
}
