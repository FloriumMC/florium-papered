package io.papermc.paper.event.connection.configuration;

import io.papermc.paper.connection.PlayerConfigurationConnection;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;

/**
 * An event that allows you to configure the player.
 * This is async and allows you to run configuration code on the player.
 * Once this event has finished execution, the player connection will continue.
 * <p>
 * This occurs after configuration, but before the player has entered the world.
 */
public class AsyncPlayerConnectionConfigureEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private PlayerConfigurationConnection connection;

    @ApiStatus.Internal
    public AsyncPlayerConnectionConfigureEvent(final PlayerConfigurationConnection connection) {
        super(true);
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
    private static final dev.florium.events.EventInstance<AsyncPlayerConnectionConfigureEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_connection_configuration_AsyncPlayerConnectionConfigureEvent(final PlayerConfigurationConnection connection) {
        this.connection = null;
        super.floriumInit(true);
        this.connection = connection;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static AsyncPlayerConnectionConfigureEvent build(final PlayerConfigurationConnection connection) {
        AsyncPlayerConnectionConfigureEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new AsyncPlayerConnectionConfigureEvent(connection);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_connection_configuration_AsyncPlayerConnectionConfigureEvent(connection);
        }
        return floriumEvent;
    }
}
