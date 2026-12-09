package dev.florium.events;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
import org.bukkit.event.server.TabCompleteEvent;
import io.papermc.paper.event.entity.EntityConstructEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;

class EventBuffersTest {
    @Test
    void completionsReuseBuffersAndResetContentsAndCancellation() {
        CommandSender sender = mock(CommandSender.class);
        TabCompleteEvent event = TabCompleteEvent.build(sender, "/first", List.of("first"));
        List<String> buffer = event.getCompletions();
        event.setCancelled(true);
        assertSame(event, TabCompleteEvent.build(sender, "/second", List.of("second")));
        assertSame(buffer, event.getCompletions());
        assertEquals(List.of("second"), buffer);
        assertFalse(event.isCancelled());
        AsyncTabCompleteEvent async = AsyncTabCompleteEvent.build(sender, "first", true, null);
        List<String> strings = async.getCompletions();
        List<AsyncTabCompleteEvent.Completion> completions = async.completions();
        strings.add("old");
        async.setHandled(true);
        async.setCancelled(true);
        assertSame(async, AsyncTabCompleteEvent.build(sender, "second", true, null));
        assertSame(strings, async.getCompletions());
        assertSame(completions, async.completions());
        assertTrue(strings.isEmpty());
        assertFalse(async.isHandled());
        assertFalse(async.isCancelled());
    }

    @Test
    void copiedBlockListsStayUnmodifiableAndDetachedFromCallers() {
        Entity entity = mock(Entity.class);
        Block first = mock(Block.class);
        Block second = mock(Block.class);
        EntityConstructEvent event = EntityConstructEvent.build(entity, List.of(first));
        ArrayList<Block> input = new ArrayList<>(List.of(second));
        assertSame(event, EntityConstructEvent.build(entity, input));
        List<Block> view = event.getBlocks();
        input.clear();
        assertEquals(List.of(second), view);
        assertThrows(UnsupportedOperationException.class, () -> view.add(first));
        assertSame(event, EntityConstructEvent.build(entity, List.of(first)));
        assertSame(view, event.getBlocks());
        assertEquals(List.of(first), view);
    }

    @Test
    void scalarAndModifierDamageOverloadsCanAlternateWithoutLeakingState() {
        Entity entity = mock(Entity.class);
        DamageSource source = mock(DamageSource.class);
        EntityDamageEvent event = EntityDamageEvent.build(entity, DamageCause.CUSTOM, source, 5);
        EntityDamageEvent.build(entity, DamageCause.CUSTOM, source, 7);
        assertEquals(7, event.getOriginalDamage(DamageModifier.BASE));
        assertFalse(event.isApplicable(DamageModifier.ARMOR));
        assertThrows(UnsupportedOperationException.class, () -> event.setDamage(DamageModifier.ARMOR, 1));
        var modifiers = new EnumMap<DamageModifier, Double>(DamageModifier.class);
        modifiers.put(DamageModifier.BASE, 10.0);
        modifiers.put(DamageModifier.ARMOR, -2.0);
        var functions = new EnumMap<DamageModifier, com.google.common.base.Function<? super Double, Double>>(DamageModifier.class);
        functions.put(DamageModifier.BASE, value -> 0.0);
        functions.put(DamageModifier.ARMOR, value -> -2.0);
        assertSame(event, EntityDamageEvent.build(entity, DamageCause.CUSTOM, source, modifiers, functions));
        assertEquals(8, event.getFinalDamage());
        event.setDamage(DamageModifier.BASE, 12);
        assertEquals(12, modifiers.get(DamageModifier.BASE));
        assertEquals(10, event.getOriginalDamage(DamageModifier.BASE));
        assertSame(event, EntityDamageEvent.build(entity, DamageCause.CUSTOM, source, 3));
        assertEquals(3, event.getFinalDamage());
        assertEquals(0, event.getOriginalDamage(DamageModifier.ARMOR));
    }

    @Test
    void scalarDamageBuildDoesNotAllocateMapsOrBoxDoublesAfterWarmup() {
        var bean = ManagementFactory.getThreadMXBean();
        assumeTrue(bean instanceof com.sun.management.ThreadMXBean);
        var allocation = (com.sun.management.ThreadMXBean) bean;
        assumeTrue(allocation.isThreadAllocatedMemorySupported());
        allocation.setThreadAllocatedMemoryEnabled(true);
        Entity entity = mock(Entity.class);
        DamageSource source = mock(DamageSource.class);
        for (int i = 0; i < 200_000; i++) EntityDamageEvent.build(entity, DamageCause.CUSTOM, source, i * 0.1).setDamage(i * 0.2);
        long thread = Thread.currentThread().threadId();
        long minimum = Long.MAX_VALUE;
        // Several batches exclude one-off VM/JIT initialization from the steady-state check.
        for (int batch = 0; batch < 5; batch++) {
            long before = allocation.getThreadAllocatedBytes(thread);
            for (int i = 0; i < 100_000; i++) EntityDamageEvent.build(entity, DamageCause.CUSTOM, source, i * 0.1).setDamage(i * 0.2);
            minimum = Math.min(minimum, allocation.getThreadAllocatedBytes(thread) - before);
        }
        assertEquals(0, minimum);
    }
}
