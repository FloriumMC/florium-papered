package dev.florium.events;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventReuseDispatchTest {
    @Test
    void synchronousEventsFromManagedWorkersExecuteOnTheOwnerThread() {
        Thread owner = Thread.currentThread();
        Server server = mock(Server.class);
        when(server.isPrimaryThread()).thenAnswer(invocation -> Thread.currentThread() == owner);
        Plugin plugin = mock(Plugin.class);
        when(plugin.isEnabled()).thenReturn(true);
        FloriumEventManager manager = new FloriumEventManager(server);
        java.util.concurrent.atomic.AtomicReference<Thread> callback = new java.util.concurrent.atomic.AtomicReference<>();
        Listener listener = new Listener() {};
        try (dev.florium.tick.VerticalTickCoordinator tick = new dev.florium.tick.VerticalTickCoordinator(owner)) {
            manager.registerEvent(com.destroystokyo.paper.event.server.ServerTickStartEvent.class, listener, EventPriority.NORMAL, (l, event) -> callback.set(Thread.currentThread()), plugin);
            java.util.concurrent.CompletableFuture<Integer> result = tick.submit(dev.florium.tick.VerticalTickCoordinator.Lane.GENERAL, () -> {
                manager.callEvent(com.destroystokyo.paper.event.server.ServerTickStartEvent.build(1));
                return 1;
            });
            assertEquals(1, tick.await(result.orTimeout(3, java.util.concurrent.TimeUnit.SECONDS)));
            assertSame(owner, callback.get());
        } finally {
            HandlerList.unregisterAll(plugin);
        }
    }

    @Test
    void listenerDiagnosticsInitializeWithTheFloriumRegistry() throws Exception {
        Class<?> command = Class.forName("io.papermc.paper.command.subcommands.DumpListenersCommand");
        io.papermc.paper.command.PaperSubcommand instance = (io.papermc.paper.command.PaperSubcommand) command.getConstructor().newInstance();
        new com.destroystokyo.paper.event.server.ServerTickStartEvent(1);
        assertTrue(EventHandlers.eventTypes().contains("com.destroystokyo.paper.event.server.ServerTickStartEvent"));
        assertTrue(instance.tabComplete(null, "dumplisteners", new String[0]).contains("com.destroystokyo.paper.event.server.ServerTickStartEvent"));
        assertThrows(UnsupportedOperationException.class, () -> EventHandlers.eventTypes().clear());
    }

    @Test
    void preparedServerDispatchDoesNotAllocateAfterWarmup() throws Throwable {
        var bean = java.lang.management.ManagementFactory.getThreadMXBean();
        org.junit.jupiter.api.Assumptions.assumeTrue(bean instanceof com.sun.management.ThreadMXBean);
        var allocation = (com.sun.management.ThreadMXBean) bean;
        org.junit.jupiter.api.Assumptions.assumeTrue(allocation.isThreadAllocatedMemorySupported());
        allocation.setThreadAllocatedMemoryEnabled(true);
        Plugin plugin = (Plugin) java.lang.reflect.Proxy.newProxyInstance(Plugin.class.getClassLoader(), new Class<?>[]{Plugin.class}, (proxy, method, args) -> switch (method.getName()) {
            case "isEnabled" -> true;
            case "equals" -> proxy == args[0];
            case "hashCode" -> System.identityHashCode(proxy);
            case "toString" -> "allocation-test-plugin";
            default -> null;
        });
        Server server = mock(Server.class);
        when(server.isPrimaryThread()).thenReturn(true);
        FloriumEventManager manager = new FloriumEventManager(server);
        TickListener listener = new TickListener();
        var method = TickListener.class.getDeclaredMethod("tick", com.destroystokyo.paper.event.server.ServerTickStartEvent.class);
        method.setAccessible(true);
        manager.registerEvent(com.destroystokyo.paper.event.server.ServerTickStartEvent.class, listener, EventPriority.NORMAL, org.bukkit.plugin.EventExecutor.create(method, com.destroystokyo.paper.event.server.ServerTickStartEvent.class), plugin);
        try {
            for (int i = 0; i < 200_000; i++) manager.callEvent(com.destroystokyo.paper.event.server.ServerTickStartEvent.build(i));
            long thread = Thread.currentThread().threadId();
            long bytes = Long.MAX_VALUE;
            for (int batch = 0; batch < 5; batch++) {
                long before = allocation.getThreadAllocatedBytes(thread);
                for (int i = 0; i < 100_000; i++) manager.callEvent(com.destroystokyo.paper.event.server.ServerTickStartEvent.build(i));
                bytes = Math.min(bytes, allocation.getThreadAllocatedBytes(thread) - before);
            }
            assertEquals(99_999, listener.tick);
            assertEquals(0, bytes, "bytes allocated by 100000 complete server event dispatches");
        } finally {
            HandlerList.unregisterAll(plugin);
        }
    }

    private static final class TickListener implements Listener {
        int tick;
        private void tick(com.destroystokyo.paper.event.server.ServerTickStartEvent event) { this.tick = event.getTickNumber(); }
    }

    @Test
    void dispatchProtectsOuterDataAndAlwaysReleasesAfterHandlerFailure() {
        Server server = mock(Server.class);
        when(server.isPrimaryThread()).thenReturn(true);
        when(server.getLogger()).thenReturn(mock(Logger.class));
        Plugin plugin = mock(Plugin.class, RETURNS_DEEP_STUBS);
        when(plugin.isEnabled()).thenReturn(true);
        FloriumEventManager manager = new FloriumEventManager(server);
        Player player = mock(Player.class);
        Location from = new Location(null, 1, 2, 3);
        Location to = new Location(null, 4, 5, 6);
        AtomicInteger calls = new AtomicInteger();
        PlayerMoveEvent outer = PlayerMoveEvent.build(player, from, to);
        Listener listener = new Listener() {};
        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            manager.registerEvent(PlayerMoveEvent.class, listener, EventPriority.NORMAL, (l, event) -> {
                if (calls.getAndIncrement() == 0) {
                    PlayerMoveEvent inner = PlayerMoveEvent.build(player, to, from);
                    assertNotSame(outer, inner);
                    manager.callEvent(inner);
                    assertSame(from, outer.getFrom());
                    assertSame(to, outer.getTo());
                } else {
                    throw new IllegalStateException("nested handler failure");
                }
            }, plugin);
            manager.callEvent(outer);
            assertEquals(2, calls.get());
            assertSame(from, outer.getFrom());
            assertSame(to, outer.getTo());
            assertSame(outer, PlayerMoveEvent.build(player, to, from));
        } finally {
            HandlerList.unregisterAll(plugin);
        }
    }
}
