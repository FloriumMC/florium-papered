package dev.florium.events;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import org.bukkit.Server;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FloriumEventManagerTest {
    @Test
    void registersDispatchesAndUnregistersBukkitListeners() {
        Server server = mock(Server.class);
        when(server.isPrimaryThread()).thenReturn(true);
        Plugin plugin = mock(Plugin.class);
        when(plugin.isEnabled()).thenReturn(true);
        FloriumEventManager manager = new FloriumEventManager(server);
        CountingListener listener = new CountingListener();
        try {
            manager.registerEvents(listener, plugin);
            manager.callEvent(new ChildEvent());
            assertEquals(1, listener.calls);
            when(plugin.isEnabled()).thenReturn(false);
            manager.callEvent(new ChildEvent());
            assertEquals(1, listener.calls);
            HandlerList.unregisterAll(plugin);
            assertFalse(TestEvent.getHandlerList().hasListeners());
        } finally {
            HandlerList.unregisterAll(plugin);
        }
    }

    @Test
    void rejectsDisabledPluginsForBothRegistrationPaths() {
        FloriumEventManager manager = new FloriumEventManager(mock(Server.class));
        Plugin plugin = mock(Plugin.class);
        CountingListener listener = new CountingListener();
        assertThrows(IllegalPluginAccessException.class, () -> manager.registerEvents(listener, plugin));
        assertThrows(IllegalPluginAccessException.class, () -> manager.registerEvent(TestEvent.class, listener, EventPriority.NORMAL, (l, e) -> {}, plugin));
    }

    @Test
    void keepsThreadChecksAndShutdownException() {
        Server server = mock(Server.class);
        FloriumEventManager manager = new FloriumEventManager(server);
        when(server.isPrimaryThread()).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> manager.callEvent(new TestEvent(true)));
        manager.callEvent(new TestEvent(false));
        when(server.isPrimaryThread()).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> manager.callEvent(new TestEvent(false)));
        manager.callEvent(new TestEvent(true));
        when(server.isStopping()).thenReturn(true);
        manager.callEvent(new TestEvent(false));
    }

    @Test
    void handlerFailureDoesNotStopRemainingListenersOrRecurseForever() {
        Server server = mock(Server.class);
        when(server.isPrimaryThread()).thenReturn(true);
        when(server.getLogger()).thenReturn(mock(Logger.class));
        Plugin plugin = mock(Plugin.class, RETURNS_DEEP_STUBS);
        when(plugin.isEnabled()).thenReturn(true);
        FloriumEventManager manager = new FloriumEventManager(server);
        Listener listener = new Listener() {};
        AtomicInteger calls = new AtomicInteger();
        try (var bukkit = mockStatic(org.bukkit.Bukkit.class)) {
            bukkit.when(org.bukkit.Bukkit::isPrimaryThread).thenReturn(true);
            manager.registerEvent(TestEvent.class, listener, EventPriority.LOW, (l, e) -> { throw new IllegalStateException("handler failure"); }, plugin);
            manager.registerEvent(com.destroystokyo.paper.event.server.ServerExceptionEvent.class, listener, EventPriority.NORMAL, (l, e) -> { throw new IllegalStateException("reporting failure"); }, plugin);
            manager.registerEvent(TestEvent.class, listener, EventPriority.HIGH, (l, e) -> calls.incrementAndGet(), plugin);
            manager.callEvent(new TestEvent());
            assertEquals(1, calls.get());
        } finally {
            HandlerList.unregisterAll(plugin);
        }
    }

    public static class TestEvent extends Event {
        private static final HandlerList HANDLERS = new HandlerList();
        public TestEvent() { super(); }
        public TestEvent(boolean async) { super(async); }
        public static HandlerList getHandlerList() { return HANDLERS; }
        @Override public HandlerList getHandlers() { return HANDLERS; }
    }

    public static class ChildEvent extends TestEvent {}

    public static class CountingListener implements Listener {
        int calls;
        @EventHandler private void handle(ChildEvent event) { this.calls++; }
    }
}
