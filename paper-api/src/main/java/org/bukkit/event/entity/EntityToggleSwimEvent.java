package org.bukkit.event.entity;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Sent when an entity's swimming status is toggled.
 */
public class EntityToggleSwimEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private boolean isSwimming;
    private boolean cancelled;

    @ApiStatus.Internal
    public EntityToggleSwimEvent(@NotNull LivingEntity livingEntity, final boolean isSwimming) {
        super(livingEntity);
        this.isSwimming = isSwimming;
    }

    /**
     * Returns {@code true} if the entity is now swims or
     * {@code false} if the entity stops swimming.
     *
     * @return new swimming state
     */
    public boolean isSwimming() {
        return this.isSwimming;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    /**
     * @apiNote This does nothing, the server and the client doesn't work
     * correctly when the server try to bypass this. A current workaround
     * exists. If you want to cancel the switch from the ground state to the
     * swimming state you need to disable the sprinting flag for the player after
     * the cancel action.
     */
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
    private static final dev.florium.events.EventInstance<EntityToggleSwimEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_EntityToggleSwimEvent(@NotNull LivingEntity livingEntity, final boolean isSwimming) {
        this.isSwimming = false;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(livingEntity);
        this.isSwimming = isSwimming;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityToggleSwimEvent build(@NotNull LivingEntity livingEntity, final boolean isSwimming) {
        EntityToggleSwimEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityToggleSwimEvent(livingEntity, isSwimming);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_EntityToggleSwimEvent(livingEntity, isSwimming);
        }
        return floriumEvent;
    }
}
