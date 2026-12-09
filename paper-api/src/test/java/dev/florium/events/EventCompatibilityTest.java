package dev.florium.events;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class EventCompatibilityTest {
    @Test
    void bukkitListsKeepOrderingSnapshotsAndGlobalUnregistration() {
        Plugin plugin = mock(Plugin.class);
        Listener listener = new Listener() {};
        HandlerList first = new HandlerList();
        HandlerList second = new HandlerList();
        EventExecutor executor = (ignored, event) -> {};
        RegisteredListener high = new RegisteredListener(listener, executor, EventPriority.HIGH, plugin, false);
        RegisteredListener low = new RegisteredListener(listener, executor, EventPriority.LOW, plugin, false);
        try {
            first.register(high);
            first.register(low);
            second.register(low);
            assertThrows(IllegalStateException.class, () -> first.register(low));
            RegisteredListener[] snapshot = first.getRegisteredListeners();
            assertArrayEquals(new RegisteredListener[]{low, high}, snapshot);
            assertTrue(HandlerList.getHandlerLists().contains(first));
            ArrayList<HandlerList> lists = HandlerList.getHandlerLists();
            lists.clear();
            assertTrue(HandlerList.getHandlerLists().contains(first));
            assertEquals(3, HandlerList.getRegisteredListeners(plugin).size());
            HandlerList.unregisterAll(listener);
            assertFalse(first.hasListeners());
            assertFalse(second.hasListeners());
            assertEquals(2, snapshot.length);
            first.register(high);
            HandlerList.unregisterAll(plugin);
            assertFalse(first.hasListeners());
        } finally {
            HandlerList.unregisterAll(plugin);
        }
    }

    @Test
    void inheritedHandlerListsPrivateHandlersAndCancellationKeepWorking() throws Exception {
        RecordingListener listener = new RecordingListener();
        Plugin plugin = mock(Plugin.class);
        var registrations = EventHooks.createRegisteredListeners(listener, plugin);
        assertEquals(1, registrations.size());
        assertEquals(2, registrations.get(ChildEvent.class).size());
        assertSame(TestEvent.getHandlerList(), EventHooks.getEventListeners(ChildEvent.class));
        ChildEvent event = new ChildEvent();
        event.setCancelled(true);
        for (RegisteredListener registration : registrations.get(ChildEvent.class)) {
            registration.callEvent(event);
        }
        assertEquals(List.of("all"), listener.calls);
        listener.calls.clear();
        event.setCancelled(false);
        for (RegisteredListener registration : registrations.get(ChildEvent.class)) {
            registration.callEvent(event);
        }
        assertEquals(2, listener.calls.size());
        assertTrue(listener.calls.containsAll(List.of("all", "active")));
    }

    @Test
    void publicExecutorFacadesUseMethodHandles() throws Exception {
        RecordingListener listener = new RecordingListener();
        var method = RecordingListener.class.getDeclaredMethod("all", ChildEvent.class);
        method.setAccessible(true);
        EventExecutor executor = io.papermc.paper.event.executor.EventExecutorFactory.create(method, ChildEvent.class);
        executor.execute(listener, new TestEvent());
        assertTrue(listener.calls.isEmpty());
        executor.execute(listener, new ChildEvent());
        assertEquals(List.of("all"), listener.calls);
        assertTrue(executor.getClass().getName().startsWith("dev.florium.events."));
        EventExecutor.create(method, ChildEvent.class).execute(listener, new ChildEvent());
        assertEquals(2, listener.calls.size());
    }

    @Test
    void missingHandlerListStillRejectsRegistration() {
        assertThrows(IllegalPluginAccessException.class, () -> EventHooks.getEventListeners(MissingHandlersEvent.class));
    }

    @Test
    void legacyLoaderKeepsWrappingHandlerFailures() throws Exception {
        Plugin plugin = mock(Plugin.class);
        Listener listener = new Listener() {
            @EventHandler public void handle(TestEvent event) {
                throw new IllegalStateException("failure");
            }
        };
        var registration = EventHooks.createLegacyRegisteredListeners(listener, plugin).get(TestEvent.class).iterator().next();
        var failure = assertThrows(org.bukkit.event.EventException.class, () -> registration.callEvent(new TestEvent()));
        assertInstanceOf(IllegalStateException.class, failure.getCause());
    }

    @Test
    void snapshotsAreBakedBeforeDispatchAndRemainStableDuringMutation() {
        int[] bakes = {0};
        HandlerList handlers = new HandlerList() {
            @Override public void bake() { bakes[0]++; super.bake(); }
        };
        Plugin plugin = mock(Plugin.class);
        Listener listener = new Listener() {};
        RegisteredListener first = new RegisteredListener(listener, (l, e) -> {}, EventPriority.LOW, plugin, false);
        RegisteredListener second = new RegisteredListener(listener, (l, e) -> {}, EventPriority.HIGH, plugin, false);
        try {
            handlers.register(first);
            var before = handlers.getRegisteredListeners();
            handlers.register(second);
            assertArrayEquals(new RegisteredListener[]{first}, before);
            assertArrayEquals(new RegisteredListener[]{first, second}, handlers.getRegisteredListeners());
            handlers.unregister(first);
            assertArrayEquals(new RegisteredListener[]{second}, handlers.getRegisteredListeners());
            assertEquals(0, bakes[0], "Dispatch must not compile a handler snapshot");
        } finally {
            HandlerList.unregisterAll(plugin);
        }
    }

    public static class TestEvent extends Event implements Cancellable {
        private static final HandlerList HANDLERS = new HandlerList();
        private boolean cancelled;
        public static HandlerList getHandlerList() { return HANDLERS; }
        @Override public HandlerList getHandlers() { return HANDLERS; }
        @Override public boolean isCancelled() { return this.cancelled; }
        @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    }

    public static class ChildEvent extends TestEvent {}

    public static class MissingHandlersEvent extends Event {
        @Override public HandlerList getHandlers() { return new HandlerList(); }
    }

    public static class RecordingListener implements Listener {
        final List<String> calls = new ArrayList<>();
        @EventHandler private void all(ChildEvent event) { this.calls.add("all"); }
        @EventHandler(ignoreCancelled = true) public void active(ChildEvent event) { this.calls.add("active"); }
    }
}
