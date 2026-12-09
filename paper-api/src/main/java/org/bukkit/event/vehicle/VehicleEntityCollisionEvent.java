package org.bukkit.event.vehicle;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Raised when a vehicle collides with an entity.
 */
public class VehicleEntityCollisionEvent extends VehicleCollisionEvent implements Cancellable {

    private Entity entity;
    private boolean cancelledPickup;
    private boolean cancelledCollision;

    private boolean cancelled;

    @ApiStatus.Internal
    public VehicleEntityCollisionEvent(@NotNull final Vehicle vehicle, @NotNull final Entity entity) {
        super(vehicle);
        this.entity = entity;
    }

    @NotNull
    public Entity getEntity() {
        return this.entity;
    }

    public boolean isPickupCancelled() {
        return this.cancelledPickup;
    }

    public void setPickupCancelled(boolean cancel) {
        this.cancelledPickup = cancel;
    }

    public boolean isCollisionCancelled() {
        return this.cancelledCollision;
    }

    public void setCollisionCancelled(boolean cancel) {
        this.cancelledCollision = cancel;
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
    private static final dev.florium.events.EventInstance<VehicleEntityCollisionEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_vehicle_VehicleEntityCollisionEvent(@NotNull final Vehicle vehicle, @NotNull final Entity entity) {
        this.entity = null;
        this.cancelledPickup = false;
        this.cancelledCollision = false;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_vehicle_VehicleCollisionEvent(vehicle);
        this.entity = entity;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static VehicleEntityCollisionEvent build(@NotNull final Vehicle vehicle, @NotNull final Entity entity) {
        VehicleEntityCollisionEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new VehicleEntityCollisionEvent(vehicle, entity);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_vehicle_VehicleEntityCollisionEvent(vehicle, entity);
        }
        return floriumEvent;
    }
}
