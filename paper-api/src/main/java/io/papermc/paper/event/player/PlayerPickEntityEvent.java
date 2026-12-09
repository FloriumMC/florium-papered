package io.papermc.paper.event.player;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Event that is fired when a player uses the pick item functionality on an entity
 * (middle-clicking an entity to get the appropriate item).
 * After the handling of this event, the contents of the source and the target slot will be swapped,
 * and the currently selected hotbar slot of the player will be set to the target slot.
 */
@NullMarked
public class PlayerPickEntityEvent extends PlayerPickItemEvent {

    private Entity entity;

    @ApiStatus.Internal
    public PlayerPickEntityEvent(final Player player, final Entity entity, final ItemStack item, final boolean includeData, final int targetSlot, final int sourceSlot) {
        super(player, item, includeData, targetSlot, sourceSlot);
        this.entity = entity;
    }

    /**
     * Retrieves the entity associated with this event.
     *
     * @return the entity involved in the event
     */
    public Entity getEntity() {
        return this.entity;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerPickEntityEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerPickEntityEvent(final Player player, final Entity entity, final ItemStack item, final boolean includeData, final int targetSlot, final int sourceSlot) {
        this.entity = null;
        super.floriumInit_io_papermc_paper_event_player_PlayerPickItemEvent(player, item, includeData, targetSlot, sourceSlot);
        this.entity = entity;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerPickEntityEvent build(final Player player, final Entity entity, final ItemStack item, final boolean includeData, final int targetSlot, final int sourceSlot) {
        PlayerPickEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerPickEntityEvent(player, entity, item, includeData, targetSlot, sourceSlot);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerPickEntityEvent(player, entity, item, includeData, targetSlot, sourceSlot);
        }
        return floriumEvent;
    }
}
