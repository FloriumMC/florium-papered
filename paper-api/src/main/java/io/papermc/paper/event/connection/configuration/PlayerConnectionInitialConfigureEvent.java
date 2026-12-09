package io.papermc.paper.event.connection.configuration;

import io.papermc.paper.connection.PlayerConfigurationConnection;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;

/**
 * Indicates that this player is being configured for the first time, meaning that the connection will start being configured automatically
 */
public class PlayerConnectionInitialConfigureEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private PlayerConfigurationConnection connection;

    @ApiStatus.Internal
    public PlayerConnectionInitialConfigureEvent(final PlayerConfigurationConnection connection) {
        super(!Bukkit.isPrimaryThread());
        this.connection = connection;
    }

    public PlayerConfigurationConnection getConnection() {
        return this.connection;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerConnectionInitialConfigureEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_connection_configuration_PlayerConnectionInitialConfigureEvent(final PlayerConfigurationConnection connection) {
        this.connection = null;
        super.floriumInit(!Bukkit.isPrimaryThread());
        this.connection = connection;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerConnectionInitialConfigureEvent build(final PlayerConfigurationConnection connection) {
        PlayerConnectionInitialConfigureEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerConnectionInitialConfigureEvent(connection);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_connection_configuration_PlayerConnectionInitialConfigureEvent(connection);
        }
        return floriumEvent;
    }
}
