package org.bukkit.event.vehicle;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Raised when a vehicle is destroyed, which could be caused by either a
 * player or the environment. This is not raised if the boat is simply
 * 'removed' due to other means.
 */
public class VehicleDestroyEvent extends VehicleEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private DamageSource damageSource;
    private Entity attacker;
    private boolean cancelled;

    @ApiStatus.Internal
    public VehicleDestroyEvent(final @NotNull Vehicle vehicle, final @NotNull DamageSource damageSource, final @Nullable Entity attacker) {
        super(vehicle);
        this.damageSource = damageSource;
        this.attacker = attacker;
    }

    /**
     * Gets the DamageSource that has destroyed the vehicle.
     *
     * @return the DamageSource that has destroyed the vehicle
     */
    @NotNull
    public DamageSource getDamageSource() {
        return this.damageSource;
    }

    /**
     * Gets the Entity that has destroyed the vehicle, potentially null
     *
     * @return the Entity that has destroyed the vehicle, potentially null
     */
    @Nullable
    public Entity getAttacker() {
        return this.attacker;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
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
    private static final dev.florium.events.EventInstance<VehicleDestroyEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_vehicle_VehicleDestroyEvent(@NotNull final Vehicle vehicle, @NotNull final DamageSource damageSource, @Nullable final Entity attacker) {
        this.damageSource = null;
        this.attacker = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_vehicle_VehicleEvent(vehicle);
        this.damageSource = damageSource;
        this.attacker = attacker;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static VehicleDestroyEvent build(@NotNull final Vehicle vehicle, @NotNull final DamageSource damageSource, @Nullable final Entity attacker) {
        VehicleDestroyEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new VehicleDestroyEvent(vehicle, damageSource, attacker);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_vehicle_VehicleDestroyEvent(vehicle, damageSource, attacker);
        }
        return floriumEvent;
    }
}
