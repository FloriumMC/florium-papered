package io.papermc.paper.event.player;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Is called when a {@link Player} untracks an {@link Entity}.
 * <p>
 * Adding or removing entities from the world at the point in time this event is called is completely
 * unsupported and should be avoided.
 * Teleporting entities in the world at the point in time this event is called yields an undefined tracker
 * behavior and should be avoided.
 */
@NullMarked
public class PlayerUntrackEntityEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Entity entity;

    @ApiStatus.Internal
    public PlayerUntrackEntityEvent(final Player player, final Entity entity) {
        super(player);
        this.entity = entity;
    }

    /**
     * Gets the entity that will be untracked
     *
     * @return the entity untracked
     */
    public Entity getEntity() {
        return this.entity;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerUntrackEntityEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerUntrackEntityEvent(final Player player, final Entity entity) {
        this.entity = null;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.entity = entity;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerUntrackEntityEvent build(final Player player, final Entity entity) {
        PlayerUntrackEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerUntrackEntityEvent(player, entity);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerUntrackEntityEvent(player, entity);
        }
        return floriumEvent;
    }
}
