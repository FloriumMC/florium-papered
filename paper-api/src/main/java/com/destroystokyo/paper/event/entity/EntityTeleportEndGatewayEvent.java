package com.destroystokyo.paper.event.entity;

import org.bukkit.Location;
import org.bukkit.block.EndGateway;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Fired any time an entity attempts to teleport in an end gateway
 */
@NullMarked
public class EntityTeleportEndGatewayEvent extends EntityTeleportEvent {

    private EndGateway gateway;

    @ApiStatus.Internal
    public EntityTeleportEndGatewayEvent(final Entity entity, final Location from, final Location to, final EndGateway gateway) {
        super(entity, from, to);
        this.gateway = gateway;
    }

    /**
     * The gateway triggering the teleport
     *
     * @return EndGateway used
     */
    public EndGateway getGateway() {
        return this.gateway;
    }


    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityTeleportEndGatewayEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_entity_EntityTeleportEndGatewayEvent(final Entity entity, final Location from, final Location to, final EndGateway gateway) {
        this.gateway = null;
        super.floriumInit_org_bukkit_event_entity_EntityTeleportEvent(entity, from, to);
        this.gateway = gateway;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityTeleportEndGatewayEvent build(final Entity entity, final Location from, final Location to, final EndGateway gateway) {
        EntityTeleportEndGatewayEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityTeleportEndGatewayEvent(entity, from, to, gateway);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_entity_EntityTeleportEndGatewayEvent(entity, from, to, gateway);
        }
        return floriumEvent;
    }
}
