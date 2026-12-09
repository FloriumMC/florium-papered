package io.papermc.paper.event.entity;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when an entity is launched upward by a Potent Sulfur geyser.
 */
@NullMarked
public class EntityPotentSulfurLaunchEvent extends EntityEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Block sulfurBlock;
    private Location sourceLocation;

    private Vector launchVelocity;

    @ApiStatus.Internal
    public EntityPotentSulfurLaunchEvent(
        final Entity entity,
        final Block sulfurBlock,
        final Location sourceLocation,
        final Vector launchVelocity
    ) {
        super(entity);
        this.sulfurBlock = sulfurBlock;
        this.sourceLocation = sourceLocation;
        this.launchVelocity = launchVelocity;
    }

    /**
     * Gets the Potent Sulfur block.
     */
    public Block getSulfurBlock() {
        return this.sulfurBlock;
    }

    /**
     * Gets the location where the geyser exits the water column.
     */
    public Location getSourceLocation() {
        return this.sourceLocation.clone();
    }

    /**
     * Gets the velocity that will be added to the entity.
     * <br>
     * This value is read-only, changes made to it <b>will not</b> have any
     * effect on the final launch velocity.
     */
    public Vector getLaunchVelocity() {
        return this.launchVelocity.clone();
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityPotentSulfurLaunchEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_EntityPotentSulfurLaunchEvent(final Entity entity, final Block sulfurBlock, final Location sourceLocation, final Vector launchVelocity) {
        this.sulfurBlock = null;
        this.sourceLocation = null;
        this.launchVelocity = null;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(entity);
        this.sulfurBlock = sulfurBlock;
        this.sourceLocation = sourceLocation;
        this.launchVelocity = launchVelocity;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityPotentSulfurLaunchEvent build(final Entity entity, final Block sulfurBlock, final Location sourceLocation, final Vector launchVelocity) {
        EntityPotentSulfurLaunchEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityPotentSulfurLaunchEvent(entity, sulfurBlock, sourceLocation, launchVelocity);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_EntityPotentSulfurLaunchEvent(entity, sulfurBlock, sourceLocation, launchVelocity);
        }
        return floriumEvent;
    }
}
