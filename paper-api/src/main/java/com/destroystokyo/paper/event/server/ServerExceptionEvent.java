package com.destroystokyo.paper.event.server;

import com.destroystokyo.paper.exception.ServerException;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called whenever an exception is thrown in a recoverable section of the server.
 */
@NullMarked
public class ServerExceptionEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private ServerException exception;
    private dev.florium.events.ExceptionReports floriumReports;



    @ApiStatus.Internal
    public ServerExceptionEvent(final ServerException exception) {
        super(!Bukkit.isPrimaryThread());
        this.exception = exception;
    }

    /**
     * Gets the wrapped exception that was thrown.
     *
     * @return Exception thrown
     */
    public ServerException getException() {
        return this.exception;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<ServerExceptionEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_server_ServerExceptionEvent(final ServerException exception) {
        this.exception = null;
        super.floriumInit(!Bukkit.isPrimaryThread());
        this.exception = exception;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ServerExceptionEvent build(final ServerException exception) {
        return floriumAcquire().floriumBuild(exception);
    }
    @ApiStatus.Internal
    public static ServerExceptionEvent floriumAcquire() {
        ServerExceptionEvent report = INSTANCE.acquire();
        if (report == null) {
            report = new ServerExceptionEvent(null);
            INSTANCE.retain(report);
        }
        return report;
    }

    @ApiStatus.Internal
    public ServerExceptionEvent floriumBuild(ServerException exception) {
        this.floriumInit_com_destroystokyo_paper_event_server_ServerExceptionEvent(exception);
        return this;
    }

    @ApiStatus.Internal
    public dev.florium.events.ExceptionReports floriumReports() {
        if (this.floriumReports == null) this.floriumReports = new dev.florium.events.ExceptionReports();
        return this.floriumReports;
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent build(@org.jspecify.annotations.Nullable String message, @org.jspecify.annotations.Nullable Throwable cause, Plugin plugin, Listener listener, Event event) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().event(report, message, cause, false, plugin, listener, event);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent build(@org.jspecify.annotations.Nullable Throwable cause, Plugin plugin, Listener listener, Event event) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().event(report, null, cause, true, plugin, listener, event);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildCommandException(@org.jspecify.annotations.Nullable String message, @org.jspecify.annotations.Nullable Throwable cause, Command command, CommandSender sender, String[] arguments) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().command(report, message, cause, false, command, sender, arguments);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildCommandException(@org.jspecify.annotations.Nullable Throwable cause, Command command, CommandSender sender, String[] arguments) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().command(report, null, cause, true, command, sender, arguments);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildTabCompleteException(@org.jspecify.annotations.Nullable String message, @org.jspecify.annotations.Nullable Throwable cause, Command command, CommandSender sender, String[] arguments) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().tabComplete(report, message, cause, false, command, sender, arguments);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildTabCompleteException(@org.jspecify.annotations.Nullable Throwable cause, Command command, CommandSender sender, String[] arguments) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().tabComplete(report, null, cause, true, command, sender, arguments);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildSchedulerException(@org.jspecify.annotations.Nullable String message, @org.jspecify.annotations.Nullable Throwable cause, BukkitTask task) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().scheduler(report, message, cause, false, task);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildSchedulerException(@org.jspecify.annotations.Nullable Throwable cause, BukkitTask task) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().scheduler(report, null, cause, true, task);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildPluginEnableDisableException(@org.jspecify.annotations.Nullable String message, @org.jspecify.annotations.Nullable Throwable cause, Plugin plugin) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().pluginEnableDisable(report, message, cause, false, plugin);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildPluginEnableDisableException(@org.jspecify.annotations.Nullable Throwable cause, Plugin plugin) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().pluginEnableDisable(report, null, cause, true, plugin);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildInternalException(@org.jspecify.annotations.Nullable String message, @org.jspecify.annotations.Nullable Throwable cause) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().internal(report, message, cause, false);
    }

    /** Builds a reused stackless report; the original cause retains its stack trace. */
    public static ServerExceptionEvent buildInternalException(@org.jspecify.annotations.Nullable Throwable cause) {
        ServerExceptionEvent report = floriumAcquire();
        return report.floriumReports().internal(report, null, cause, true);
    }

}
