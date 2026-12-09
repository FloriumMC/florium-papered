package dev.florium.events;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerCommandException;
import com.destroystokyo.paper.exception.ServerEventException;
import com.destroystokyo.paper.exception.ServerInternalException;
import com.destroystokyo.paper.exception.ServerPluginEnableDisableException;
import com.destroystokyo.paper.exception.ServerSchedulerException;
import com.destroystokyo.paper.exception.ServerTabCompleteException;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.ApiStatus;

/** Stackless, reusable notification payloads owned by a ServerExceptionEvent dispatch slot. */
@ApiStatus.Internal
public final class ExceptionReports {
    private EventFailure event;
    private CommandFailure command;
    private TabCompleteFailure tabComplete;
    private SchedulerFailure scheduler;
    private PluginFailure pluginEnableDisable;
    private InternalFailure internal;

    public ServerExceptionEvent event(ServerExceptionEvent report, String message, Throwable cause, boolean causeMessage, Plugin plugin, Listener listener, Event event) {
        if (this.event == null || contains(cause, this.event)) {
            this.event = new EventFailure(plugin, listener, event);
        }
        this.event.reset(message, cause, causeMessage, plugin, listener, event);
        return report.floriumBuild(this.event);
    }

    private static final class EventFailure extends ServerEventException {
        private EventFailure(Plugin plugin, Listener listener, Event event) {
            super(null, null, false, false, plugin, listener, event);
        }

        private void reset(String message, Throwable cause, boolean causeMessage, Plugin plugin, Listener listener, Event event) {
            this.floriumReset(message, cause, causeMessage, plugin, listener, event);
        }
    }

    public ServerExceptionEvent command(ServerExceptionEvent report, String message, Throwable cause, boolean causeMessage, Command command, CommandSender sender, String[] arguments) {
        if (this.command == null || contains(cause, this.command)) {
            this.command = new CommandFailure(command, sender, arguments);
        }
        this.command.reset(message, cause, causeMessage, command, sender, arguments);
        return report.floriumBuild(this.command);
    }

    private static final class CommandFailure extends ServerCommandException {
        private CommandFailure(Command command, CommandSender sender, String[] arguments) {
            super(null, null, false, false, command, sender, arguments);
        }

        private void reset(String message, Throwable cause, boolean causeMessage, Command command, CommandSender sender, String[] arguments) {
            this.floriumReset(message, cause, causeMessage, command, sender, arguments);
        }
    }

    public ServerExceptionEvent tabComplete(ServerExceptionEvent report, String message, Throwable cause, boolean causeMessage, Command command, CommandSender sender, String[] arguments) {
        if (this.tabComplete == null || contains(cause, this.tabComplete)) {
            this.tabComplete = new TabCompleteFailure(command, sender, arguments);
        }
        this.tabComplete.reset(message, cause, causeMessage, command, sender, arguments);
        return report.floriumBuild(this.tabComplete);
    }

    private static final class TabCompleteFailure extends ServerTabCompleteException {
        private TabCompleteFailure(Command command, CommandSender sender, String[] arguments) {
            super(null, null, false, false, command, sender, arguments);
        }

        private void reset(String message, Throwable cause, boolean causeMessage, Command command, CommandSender sender, String[] arguments) {
            this.floriumReset(message, cause, causeMessage, command, sender, arguments);
        }
    }

    public ServerExceptionEvent scheduler(ServerExceptionEvent report, String message, Throwable cause, boolean causeMessage, BukkitTask task) {
        if (this.scheduler == null || contains(cause, this.scheduler)) {
            this.scheduler = new SchedulerFailure(task);
        }
        this.scheduler.reset(message, cause, causeMessage, task);
        return report.floriumBuild(this.scheduler);
    }

    private static final class SchedulerFailure extends ServerSchedulerException {
        private SchedulerFailure(BukkitTask task) {
            super(null, null, false, false, task);
        }

        private void reset(String message, Throwable cause, boolean causeMessage, BukkitTask task) {
            this.floriumReset(message, cause, causeMessage, task);
        }
    }

    public ServerExceptionEvent pluginEnableDisable(ServerExceptionEvent report, String message, Throwable cause, boolean causeMessage, Plugin plugin) {
        if (this.pluginEnableDisable == null || contains(cause, this.pluginEnableDisable)) {
            this.pluginEnableDisable = new PluginFailure(plugin);
        }
        this.pluginEnableDisable.reset(message, cause, causeMessage, plugin);
        return report.floriumBuild(this.pluginEnableDisable);
    }

    private static final class PluginFailure extends ServerPluginEnableDisableException {
        private PluginFailure(Plugin plugin) {
            super(null, null, false, false, plugin);
        }

        private void reset(String message, Throwable cause, boolean causeMessage, Plugin plugin) {
            this.floriumReset(message, cause, causeMessage, plugin);
        }
    }

    public ServerExceptionEvent internal(ServerExceptionEvent report, String message, Throwable cause, boolean causeMessage) {
        if (this.internal == null || contains(cause, this.internal)) {
            this.internal = new InternalFailure();
        }
        this.internal.reset(message, cause, causeMessage);
        return report.floriumBuild(this.internal);
    }

    private static final class InternalFailure extends ServerInternalException {
        private InternalFailure() {
            super(null, null, false, false);
        }

        private void reset(String message, Throwable cause, boolean causeMessage) {
            this.floriumResetMessage(message, cause, causeMessage);
        }
    }

    private static boolean contains(Throwable cause, Throwable candidate) {
        if (candidate == null) return false;
        Throwable slow = cause;
        Throwable fast = cause;
        while (fast != null) {
            if (fast == candidate) return true;
            fast = fast.getCause();
            if (fast == null) return false;
            if (fast == candidate) return true;
            fast = fast.getCause();
            slow = slow.getCause();
            if (fast == candidate) return true;
            if (fast == slow) return false; // An already cyclic input must not hang reporting.
        }
        return false;
    }
}
