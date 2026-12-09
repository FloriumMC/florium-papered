package io.papermc.paper.event.player;

import java.util.Set;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when a {@link Player} clicks a side on a sign that causes a command to run.
 * <p>
 * This command is run with elevated permissions which allows players to access commands on signs they wouldn't
 * normally be able to run.
 */
@NullMarked
public class PlayerSignCommandPreprocessEvent extends PlayerCommandPreprocessEvent {

    private Sign sign;
    private Side side;

    @ApiStatus.Internal
    public PlayerSignCommandPreprocessEvent(final Player player, final String message, final Set<Player> recipients, final Sign sign, final Side side) {
        super(player, message, recipients);
        this.sign = sign;
        this.side = side;
    }

    /**
     * Gets the sign that the command originated from.
     *
     * @return the sign
     */
    public Sign getSign() {
        return this.sign;
    }

    /**
     * Gets the side of the sign that the command originated from.
     *
     * @return the sign side
     */
    public Side getSide() {
        return this.side;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerSignCommandPreprocessEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerSignCommandPreprocessEvent(final Player player, final String message, final Set<Player> recipients, final Sign sign, final Side side) {
        this.sign = null;
        this.side = null;
        super.floriumInit_org_bukkit_event_player_PlayerCommandPreprocessEvent(player, message, recipients);
        this.sign = sign;
        this.side = side;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerSignCommandPreprocessEvent build(final Player player, final String message, final Set<Player> recipients, final Sign sign, final Side side) {
        PlayerSignCommandPreprocessEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerSignCommandPreprocessEvent(player, message, recipients, sign, side);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerSignCommandPreprocessEvent(player, message, recipients, sign, side);
        }
        return floriumEvent;
    }
}
