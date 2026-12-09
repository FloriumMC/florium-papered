package dev.florium.events;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.exception.ServerEventException;
import com.destroystokyo.paper.exception.ServerCommandException;
import com.destroystokyo.paper.exception.ServerTabCompleteException;
import com.destroystokyo.paper.exception.ServerSchedulerException;
import com.destroystokyo.paper.exception.ServerPluginEnableDisableException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.management.ManagementFactory;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.*;

class ExceptionReportsTest {
    @Test
    void reusesEventWrappersAndUpdatesAllMetadataWithoutLosingCauseTraces() {
        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            Plugin firstPlugin = mock(Plugin.class);
            Plugin nextPlugin = mock(Plugin.class);
            Listener firstListener = new Listener() {};
            Listener nextListener = new Listener() {};
            Event firstEvent = new EventCompatibilityTest.TestEvent();
            Event nextEvent = new EventCompatibilityTest.ChildEvent();
            Throwable firstCause = new IllegalStateException("first cause");
            Throwable nextCause = new IllegalArgumentException("next cause");
            ServerExceptionEvent report = ServerExceptionEvent.build("first", firstCause, firstPlugin, firstListener, firstEvent);
            ServerEventException payload = (ServerEventException) report.getException();
            assertSame(report, ServerExceptionEvent.build("next", nextCause, nextPlugin, nextListener, nextEvent));
            assertSame(payload, report.getException());
            assertEquals("next", payload.getMessage());
            assertSame(nextCause, payload.getCause());
            assertSame(nextPlugin, payload.getResponsiblePlugin());
            assertSame(nextListener, payload.getListener());
            assertSame(nextEvent, payload.getEvent());
            assertEquals(0, payload.getStackTrace().length);
            assertTrue(nextCause.getStackTrace().length > 0);
            StringWriter trace = new StringWriter();
            payload.printStackTrace(new PrintWriter(trace));
            assertTrue(trace.toString().contains("Caused by: java.lang.IllegalArgumentException: next cause"));
            ServerEventException legacy = new ServerEventException("legacy", firstCause, firstPlugin, firstListener, firstEvent);
            assertTrue(legacy.getStackTrace().length > 0);
            assertEquals("legacy", legacy.getMessage());
            assertSame(firstCause, legacy.getCause());
        }
    }

    @Test
    void nestedReportsUseSeparatePayloadsAndReuseTheOuterSlotAfterwards() {
        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            Throwable first = new IllegalStateException("outer");
            Throwable second = new IllegalStateException("inner");
            ServerExceptionEvent outer = ServerExceptionEvent.buildInternalException(first);
            ServerException payload = outer.getException();
            EventInstance.enter(outer);
            try {
                ServerExceptionEvent inner = ServerExceptionEvent.buildInternalException(second);
                assertNotSame(outer, inner);
                assertNotSame(payload, inner.getException());
                assertSame(first, payload.getCause());
                assertEquals(first.toString(), payload.getMessage());
                assertSame(second, inner.getException().getCause());
            } finally {
                EventInstance.exit(outer);
            }
            assertSame(outer, ServerExceptionEvent.buildInternalException(second));
            assertSame(payload, outer.getException());
        }
    }

    @Test
    void commandSchedulerAndLifecycleReportsRetainTheirBukkitTypesAndData() {
        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            Throwable cause = new RuntimeException("failure");
            Command command = mock(Command.class);
            CommandSender sender = mock(CommandSender.class);
            String[] arguments = {"test"};
            ServerCommandException commandFailure = (ServerCommandException) ServerExceptionEvent.buildCommandException(cause, command, sender, arguments).getException();
            assertSame(command, commandFailure.getCommand());
            assertSame(sender, commandFailure.getCommandSender());
            assertSame(arguments, commandFailure.getArguments());
            assertInstanceOf(ServerTabCompleteException.class, ServerExceptionEvent.buildTabCompleteException("tab", cause, command, sender, arguments).getException());
            Plugin plugin = mock(Plugin.class);
            BukkitTask task = mock(BukkitTask.class);
            when(task.getOwner()).thenReturn(plugin);
            ServerSchedulerException scheduler = (ServerSchedulerException) ServerExceptionEvent.buildSchedulerException(cause, task).getException();
            assertSame(task, scheduler.getTask());
            assertSame(plugin, scheduler.getResponsiblePlugin());
            assertSame(scheduler, ServerExceptionEvent.buildSchedulerException("task", cause, task).getException());
            assertEquals("task", scheduler.getMessage());
            assertInstanceOf(ServerPluginEnableDisableException.class, ServerExceptionEvent.buildPluginEnableDisableException(cause, plugin).getException());
            assertSame(commandFailure, ServerExceptionEvent.buildCommandException("next command", cause, command, sender, arguments).getException());
        }
    }

    @Test
    void reportingThePreviousPayloadAsCauseDoesNotCreateASelfCause() {
        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            Throwable original = new IllegalStateException("original");
            ServerException previous = ServerExceptionEvent.buildInternalException(original).getException();
            ServerException next = ServerExceptionEvent.buildInternalException(previous).getException();
            assertNotSame(previous, next);
            assertSame(previous, next.getCause());
            assertSame(original, previous.getCause());
            Throwable indirect = new IllegalStateException("indirect", next);
            ServerException third = ServerExceptionEvent.buildInternalException(indirect).getException();
            assertNotSame(next, third);
            assertSame(indirect, third.getCause());
            assertSame(previous, next.getCause());
        }
    }

    @Test
    void warmedPayloadFactoryAllocatesNoWrapperOrStackObjects() {
        var bean = ManagementFactory.getThreadMXBean();
        assumeTrue(bean instanceof com.sun.management.ThreadMXBean);
        var allocation = (com.sun.management.ThreadMXBean) bean;
        assumeTrue(allocation.isThreadAllocatedMemorySupported());
        allocation.setThreadAllocatedMemoryEnabled(true);
        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            // Skip Mockito's static Bukkit interception in the measured payload-only path.
            PayloadReport report = new PayloadReport();
            ExceptionReports cache = new ExceptionReports();
            Plugin plugin = mock(Plugin.class);
            Listener listener = new Listener() {};
            Event event = new EventCompatibilityTest.TestEvent();
            Throwable cause = new IllegalStateException("original");
            for (int i = 0; i < 200_000; i++) cache.event(report, "failure", cause, false, plugin, listener, event);
            ServerException payload = report.payload;
            long minimum = Long.MAX_VALUE;
            long thread = Thread.currentThread().threadId();
            for (int batch = 0; batch < 5; batch++) {
                long before = allocation.getThreadAllocatedBytes(thread);
                for (int i = 0; i < 100_000; i++) cache.event(report, "failure", cause, false, plugin, listener, event);
                minimum = Math.min(minimum, allocation.getThreadAllocatedBytes(thread) - before);
            }
            assertSame(payload, report.payload);
            assertEquals(0, minimum);
        }
    }

    private static final class PayloadReport extends ServerExceptionEvent {
        ServerException payload;
        PayloadReport() { super(null); }
        @Override public ServerExceptionEvent floriumBuild(ServerException payload) {
            this.payload = payload;
            return this;
        }
    }
}
