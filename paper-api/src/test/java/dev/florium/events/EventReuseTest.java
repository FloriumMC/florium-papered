package dev.florium.events;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import com.destroystokyo.paper.exception.ServerException;
import java.util.concurrent.Executors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.damage.DamageSource;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventReuseTest {
    @Test
    void rewritesPlayerAndLocationsAndResetsCancellation() {
        Player first = mock(Player.class);
        Player second = mock(Player.class);
        Location from = new Location(null, 1, 2, 3);
        Location to = new Location(null, 4, 5, 6);
        PlayerMoveEvent event = PlayerMoveEvent.build(first, from, to);
        event.setCancelled(true);
        PlayerMoveEvent next = PlayerMoveEvent.build(second, to, from);
        assertSame(event, next);
        assertSame(second, next.getPlayer());
        assertSame(to, next.getFrom());
        assertSame(from, next.getTo());
        assertFalse(next.isCancelled());
        assertNotSame(next, new PlayerMoveEvent(first, from, to));
    }

    @Test
    void overloadsRestoreInheritedAndInitializerDefaults() {
        Player player = mock(Player.class);
        Location location = new Location(null, 1, 2, 3);
        PlayerPortalEvent event = PlayerPortalEvent.build(player, location, location, TeleportCause.COMMAND, 5, false, 9);
        event.setCancelled(true);
        PlayerPortalEvent next = PlayerPortalEvent.build(player, location, location);
        assertSame(event, next);
        assertEquals(128, next.getSearchRadius());
        assertEquals(16, next.getCreationRadius());
        assertTrue(next.getCanCreatePortal());
        assertEquals(TeleportCause.UNKNOWN, next.getCause());
        assertFalse(next.isCancelled());
        assertTrue(next.getRelativeTeleportationFlags().isEmpty());
    }

    @Test
    void resetsDamageAndOriginalDamageAcrossInheritedConstructors() {
        Entity attacker = mock(Entity.class);
        Entity target = mock(Entity.class);
        DamageSource source = mock(DamageSource.class);
        EntityDamageByEntityEvent event = EntityDamageByEntityEvent.build(attacker, target, DamageCause.ENTITY_ATTACK, source, 5);
        event.setDamage(20);
        event.setCancelled(true);
        EntityDamageByEntityEvent next = EntityDamageByEntityEvent.build(target, attacker, DamageCause.PROJECTILE, source, 7);
        assertSame(event, next);
        assertSame(target, next.getDamager());
        assertSame(attacker, next.getEntity());
        assertEquals(7, next.getDamage());
        assertEquals(7, next.getOriginalDamage(org.bukkit.event.entity.EntityDamageEvent.DamageModifier.BASE));
        assertFalse(next.isCancelled());
    }

    @Test
    void nestedDispatchDoesNotOverwriteOuterAndReusesBothDepths() {
        ServerTickStartEvent outer = ServerTickStartEvent.build(1);
        EventInstance.enter(outer);
        try {
            ServerTickStartEvent inner = ServerTickStartEvent.build(2);
            assertNotSame(outer, inner);
            assertEquals(1, outer.getTickNumber());
            EventInstance.enter(inner);
            try {
                assertNotSame(inner, ServerTickStartEvent.build(3));
            } finally {
                EventInstance.exit(inner);
            }
            assertSame(inner, ServerTickStartEvent.build(4));
        } finally {
            EventInstance.exit(outer);
        }
        assertSame(outer, ServerTickStartEvent.build(5));
    }

    @Test
    void independentThreadsKeepIndependentInstances() throws Exception {
        ServerTickStartEvent event = ServerTickStartEvent.build(10);
        try (var executor = Executors.newSingleThreadExecutor()) {
            ServerTickStartEvent other = executor.submit(() -> ServerTickStartEvent.build(20)).get();
            assertNotSame(event, other);
            assertEquals(10, event.getTickNumber());
            assertEquals(20, other.getTickNumber());
            assertSame(other, executor.submit(() -> ServerTickStartEvent.build(30)).get());
        }
    }

    @Test
    void serverExceptionsRecomputeAsyncStateOnEveryBuild() {
        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            ServerException first = new ServerException("first");
            ServerExceptionEvent event = ServerExceptionEvent.build(first);
            assertFalse(event.isAsynchronous());
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(false);
            ServerException second = new ServerException("second");
            assertSame(event, ServerExceptionEvent.build(second));
            assertSame(second, event.getException());
            assertTrue(event.isAsynchronous());
        }
    }
}
