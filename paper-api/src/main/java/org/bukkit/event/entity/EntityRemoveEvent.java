package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when an {@link Entity} is removed.
 * <p>
 * This event should only be used for monitoring. The result
 * of modifying the entity during or after this event is unspecified.
 * This event is not called for a {@link org.bukkit.entity.Player}.
 * <p>
 * It differs from {@link com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent} as to when it is called.
 * Modifications to the entity, as noted above, are not defined and are expected to not be persisted in e.g., chunk
 * unloads.
 */
public class EntityRemoveEvent extends EntityEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Cause cause;

    @ApiStatus.Internal
    public EntityRemoveEvent(@NotNull Entity entity, @NotNull Cause cause) {
        super(entity);
        this.cause = cause;
    }

    /**
     * Gets the cause why the entity got removed.
     *
     * @return the cause why the entity got removed
     */
    @NotNull
    public Cause getCause() {
        return this.cause;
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

    /**
     * Represents various ways an entity gets removed.
     */
    public enum Cause {
        /**
         * When an entity dies.
         */
        DEATH,
        /**
         * When an entity does despawn. This includes mobs which are too far away,
         * items or arrows which lay to long on the ground or area effect cloud.
         */
        DESPAWN,
        /**
         * When an entity gets removed because it drops as an item.
         * For example, trident or falling sand.
         * <p>
         * <b>Note:</b> Depending on other factors, such as gamerules, no item will actually drop,
         * the cause, however, will still be drop.
         */
        DROP,
        /**
         * When an entity gets removed because it enters a block.
         * For example, bees or silverfish.
         */
        ENTER_BLOCK,
        /**
         * When an entity gets removed because it exploded.
         * For example, creepers, tnt or firework.
         */
        EXPLODE,
        /**
         * When an entity gets removed because it hit something. This mainly applies to projectiles.
         */
        HIT,
        /**
         * When an entity gets removed because it merges with another one.
         * For example, items or xp.
         */
        MERGE,
        /**
         * When an entity gets removed because it is too far below the world.
         * This only applies to entities which get removed immediately,
         * some entities get damage instead.
         */
        OUT_OF_WORLD,
        /**
         * When an entity gets removed because it got pickup.
         * For example, items, arrows, xp or parrots which get on a player shoulder.
         */
        PICKUP,
        /**
         * When an entity gets removed with a player because the player quits the game.
         * For example, a boat which gets removed with the player when he quits.
         */
        PLAYER_QUIT,
        /**
         * When a plugin manually removes an entity.
         */
        PLUGIN,
        /**
         * When an entity gets removed because it transforms into another one.
         */
        TRANSFORMATION,
        /**
         * When the chunk an entity is in gets unloaded.
         */
        UNLOAD,
        DISCARD
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityRemoveEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_EntityRemoveEvent(@NotNull Entity entity, @NotNull Cause cause) {
        this.cause = null;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(entity);
        this.cause = cause;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityRemoveEvent build(@NotNull Entity entity, @NotNull Cause cause) {
        EntityRemoveEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityRemoveEvent(entity, cause);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_EntityRemoveEvent(entity, cause);
        }
        return floriumEvent;
    }
}
