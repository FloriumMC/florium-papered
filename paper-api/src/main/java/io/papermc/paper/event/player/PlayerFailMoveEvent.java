package io.papermc.paper.event.player;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Runs when a player attempts to move, but is prevented from doing so by the server
 */
@NullMarked
public class PlayerFailMoveEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private FailReason failReason;
    private Location from;
    private Location to;
    private boolean allowed;
    private boolean logWarning;

    @ApiStatus.Internal
    public PlayerFailMoveEvent(final Player player, final FailReason failReason, final boolean allowed, final boolean logWarning, final Location from, final Location to) {
        super(player);
        this.failReason = failReason;
        this.allowed = allowed;
        this.logWarning = logWarning;
        this.from = from;
        this.to = to;
    }

    /**
     * Gets the reason this movement was prevented by the server
     *
     * @return The reason the movement was prevented
     */
    public FailReason getFailReason() {
        return this.failReason;
    }

    /**
     * Gets the location this player moved from
     *
     * @return Location the player moved from
     */
    public Location getFrom() {
        return this.from.clone();
    }

    /**
     * Gets the location this player tried to move to
     *
     * @return Location the player tried to move to
     */
    public Location getTo() {
        return this.to.clone();
    }

    /**
     * Gets if the check should be bypassed, allowing the movement
     *
     * @return whether to bypass the check
     */
    public boolean isAllowed() {
        return this.allowed;
    }

    /**
     * Set if the check should be bypassed and the movement should be allowed
     *
     * @param allowed whether to bypass the check
     */
    public void setAllowed(final boolean allowed) {
        this.allowed = allowed;
    }

    /**
     * Gets if warnings will be printed to console. e.g. "Player123 moved too quickly!"
     *
     * @return whether to log warnings
     */
    public boolean getLogWarning() {
        return this.logWarning;
    }

    /**
     * Set if a warning is printed to console. e.g. "Player123 moved too quickly!"
     *
     * @param logWarning whether to log warnings
     */
    public void setLogWarning(final boolean logWarning) {
        this.logWarning = logWarning;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public enum FailReason {
        MOVED_INTO_UNLOADED_CHUNK, // Only fired if the world setting prevent-moving-into-unloaded-chunks is true
        MOVED_TOO_QUICKLY,
        MOVED_WRONGLY,
        CLIPPED_INTO_BLOCK
    }


    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerFailMoveEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerFailMoveEvent(final Player player, final FailReason failReason, final boolean allowed, final boolean logWarning, final Location from, final Location to) {
        this.failReason = null;
        this.from = null;
        this.to = null;
        this.allowed = false;
        this.logWarning = false;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.failReason = failReason;
        this.allowed = allowed;
        this.logWarning = logWarning;
        this.from = from;
        this.to = to;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerFailMoveEvent build(final Player player, final FailReason failReason, final boolean allowed, final boolean logWarning, final Location from, final Location to) {
        PlayerFailMoveEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerFailMoveEvent(player, failReason, allowed, logWarning, from, to);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerFailMoveEvent(player, failReason, allowed, logWarning, from, to);
        }
        return floriumEvent;
    }
}
