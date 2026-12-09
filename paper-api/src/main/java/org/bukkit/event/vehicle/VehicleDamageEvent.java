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
 * Raised when a vehicle receives damage.
 */
public class VehicleDamageEvent extends VehicleEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private DamageSource damageSource;
    private Entity attacker;
    private double damage;

    private boolean cancelled;

    @ApiStatus.Internal
    public VehicleDamageEvent(final @NotNull Vehicle vehicle, final @NotNull DamageSource damageSource, final @Nullable Entity attacker, final double damage) {
        super(vehicle);
        this.damageSource = damageSource;
        this.attacker = attacker;
        this.damage = damage;
    }

    /**
     * Gets the DamageSource that caused the damage.
     *
     * @return the DamageSource that caused the damage
     */
    @NotNull
    public DamageSource getDamageSource() {
        return this.damageSource;
    }

    /**
     * Gets the Entity that is attacking the vehicle
     *
     * @return the Entity that is attacking the vehicle
     */
    @Nullable
    public Entity getAttacker() {
        return this.attacker;
    }

    /**
     * Gets the damage done to the vehicle
     *
     * @return the damage done to the vehicle
     */
    public double getDamage() {
        return this.damage;
    }

    /**
     * Sets the damage done to the vehicle
     *
     * @param damage The damage
     */
    public void setDamage(double damage) {
        this.damage = damage;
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
    private static final dev.florium.events.EventInstance<VehicleDamageEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_vehicle_VehicleDamageEvent(@NotNull final Vehicle vehicle, @NotNull final DamageSource damageSource, @Nullable final Entity attacker, final double damage) {
        this.damageSource = null;
        this.attacker = null;
        this.damage = 0;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_vehicle_VehicleEvent(vehicle);
        this.damageSource = damageSource;
        this.attacker = attacker;
        this.damage = damage;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static VehicleDamageEvent build(@NotNull final Vehicle vehicle, @NotNull final DamageSource damageSource, @Nullable final Entity attacker, final double damage) {
        VehicleDamageEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new VehicleDamageEvent(vehicle, damageSource, attacker, damage);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_vehicle_VehicleDamageEvent(vehicle, damageSource, attacker, damage);
        }
        return floriumEvent;
    }
}
