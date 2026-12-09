package dev.florium.events;

import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import java.lang.management.ManagementFactory;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.RegisteredListener;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class MethodHandleDispatchTest {
    private static int staticCalls;

    @Test
    void boundPrivateAndStaticHandlersKeepTypeFiltering() throws Throwable {
        Target target = new Target();
        var instance = Target.class.getDeclaredMethod("instance", ServerTickStartEvent.class);
        instance.setAccessible(true);
        RegisteredListener registration = new RegisteredListener(target, EventExecutor.create(instance, ServerTickStartEvent.class), EventPriority.NORMAL, null, false);
        registration.floriumDispatch(ServerTickStartEvent.build(7));
        registration.floriumDispatch(new EventCompatibilityTest.TestEvent());
        assertEquals(7, target.lastTick);
        var method = Target.class.getDeclaredMethod("statik", ServerTickStartEvent.class);
        method.setAccessible(true);
        RegisteredListener statik = new RegisteredListener(target, EventExecutor.create(method, ServerTickStartEvent.class), EventPriority.NORMAL, null, false);
        staticCalls = 0;
        statik.floriumDispatch(ServerTickStartEvent.build(3));
        assertEquals(3, staticCalls);
    }

    @Test
    void subclassOverridesAndCustomExecutorsArePreserved() throws Throwable {
        AtomicInteger calls = new AtomicInteger();
        RegisteredListener registration = new RegisteredListener(new Listener() {}, (l, e) -> calls.incrementAndGet(), EventPriority.NORMAL, null, false) {
            @Override public void callEvent(Event event) throws org.bukkit.event.EventException {
                calls.addAndGet(10);
                super.callEvent(event);
            }
        };
        registration.floriumDispatch(ServerTickStartEvent.build(1));
        assertEquals(11, calls.get());
    }

    @Test
    void legacyHandlesStillWrapExceptionsAndCancellationIsRespected() throws Throwable {
        Listener listener = new Listener() {};
        AtomicInteger calls = new AtomicInteger();
        RegisteredListener registration = new RegisteredListener(listener, (l, e) -> calls.incrementAndGet(), EventPriority.NORMAL, null, true);
        EventCompatibilityTest.TestEvent event = new EventCompatibilityTest.TestEvent();
        event.setCancelled(true);
        registration.floriumDispatch(event);
        assertEquals(0, calls.get());
        event.setCancelled(false);
        registration.floriumDispatch(event);
        assertEquals(1, calls.get());
        Listener failing = new Listener() {
            @org.bukkit.event.EventHandler public void fail(EventCompatibilityTest.TestEvent value) { throw new IllegalArgumentException("failure"); }
        };
        var registered = EventHooks.createLegacyRegisteredListeners(failing, null).get(EventCompatibilityTest.TestEvent.class).iterator().next();
        var failure = assertThrows(org.bukkit.event.EventException.class, () -> registered.floriumDispatch(event));
        assertInstanceOf(IllegalArgumentException.class, failure.getCause());
    }

    @Test
    void warmedBuildAndBoundInvocationAllocateNoObjects() throws Throwable {
        var bean = ManagementFactory.getThreadMXBean();
        assumeTrue(bean instanceof com.sun.management.ThreadMXBean);
        var allocation = (com.sun.management.ThreadMXBean) bean;
        assumeTrue(allocation.isThreadAllocatedMemorySupported());
        allocation.setThreadAllocatedMemoryEnabled(true);
        Target target = new Target();
        var method = Target.class.getDeclaredMethod("instance", ServerTickStartEvent.class);
        method.setAccessible(true);
        RegisteredListener registration = new RegisteredListener(target, EventExecutor.create(method, ServerTickStartEvent.class), EventPriority.NORMAL, null, false);
        for (int i = 0; i < 200_000; i++) registration.floriumDispatch(ServerTickStartEvent.build(i));
        long thread = Thread.currentThread().threadId();
        long bytes = Long.MAX_VALUE;
        for (int batch = 0; batch < 5; batch++) {
            long before = allocation.getThreadAllocatedBytes(thread);
            for (int i = 0; i < 100_000; i++) registration.floriumDispatch(ServerTickStartEvent.build(i));
            bytes = Math.min(bytes, allocation.getThreadAllocatedBytes(thread) - before);
        }
        assertEquals(99_999, target.lastTick);
        assertEquals(0, bytes, "bytes allocated by 100000 warmed build/MethodHandle calls");
    }

    private static final class Target implements Listener {
        int lastTick;
        private void instance(ServerTickStartEvent event) { this.lastTick = event.getTickNumber(); }
        private static void statik(ServerTickStartEvent event) { staticCalls += event.getTickNumber(); }
    }
}
