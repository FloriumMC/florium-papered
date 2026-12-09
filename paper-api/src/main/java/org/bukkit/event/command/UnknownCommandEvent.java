package org.bukkit.event.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Thrown when a player executes a command that is not defined
 */
@NullMarked
public class UnknownCommandEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private CommandSourceStack commandSource;
    private String commandLine;
    private @Nullable Component message;

    @ApiStatus.Internal
    public UnknownCommandEvent(final CommandSourceStack commandSource, final String commandLine, final @Nullable Component message) {
        super(false);
        this.commandSource = commandSource;
        this.commandLine = commandLine;
        this.message = message;
    }

    /**
     * Gets the CommandSender
     *
     * @return sender of the command
     */
    public CommandSender getSender() {
        return this.commandSource.getSender();
    }

    /**
     * Gets the command source associated with this event
     *
     * @return the {@link CommandSourceStack}
     */
    public CommandSourceStack getCommandSource() {
        return this.commandSource;
    }

    /**
     * Gets the command that was sent
     *
     * @return command sent
     */
    public String getCommandLine() {
        return this.commandLine;
    }

    /**
     * Gets the message that will be returned
     *
     * @return unknown command message
     * @apiNote use {@link #message()}
     */
    public @Nullable String getMessage() {
        return this.message == null ? null : LegacyComponentSerializer.legacySection().serialize(this.message);
    }

    /**
     * Sets the message that will be returned
     * <p>
     * Set to {@code null} to avoid any message being sent
     *
     * @param message the message to be returned, or {@code null}
     * @apiNote use {@link #message(Component)}
     */
    public void setMessage(@Nullable String message) {
        this.message(message == null ? null : LegacyComponentSerializer.legacySection().deserialize(message));
    }

    /**
     * Gets the message that will be returned
     *
     * @return unknown command message
     */
    @Contract(pure = true)
    public @Nullable Component message() {
        return this.message;
    }

    /**
     * Sets the message that will be returned
     * <p>
     * Set to {@code null} to avoid any message being sent
     *
     * @param message the message to be returned, or {@code null}
     */
    public void message(@Nullable Component message) {
        this.message = message;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<UnknownCommandEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_command_UnknownCommandEvent(final CommandSourceStack commandSource, final String commandLine, @Nullable final Component message) {
        this.commandSource = null;
        this.commandLine = null;
        this.message = null;
        super.floriumInit(false);
        this.commandSource = commandSource;
        this.commandLine = commandLine;
        this.message = message;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static UnknownCommandEvent build(final CommandSourceStack commandSource, final String commandLine, @Nullable final Component message) {
        UnknownCommandEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new UnknownCommandEvent(commandSource, commandLine, message);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_command_UnknownCommandEvent(commandSource, commandLine, message);
        }
        return floriumEvent;
    }
}

