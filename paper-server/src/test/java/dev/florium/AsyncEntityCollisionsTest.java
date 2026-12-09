package dev.florium;

import ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import net.minecraft.server.level.ServerPlayer;
import ca.spottedleaf.moonrise.common.util.TickThread;
import io.papermc.paper.configuration.WorldConfiguration;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.PlayerTeam;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@Normal
class AsyncEntityCollisionsTest {
    private static final AABB BOX = new AABB(-1, 0, -1, 1, 2, 1);

    @AfterEach
    void clearRequests() {
        AsyncEntityCollisions.shutdown();
        FloriumScheduler.flushQueue();
    }

    @Test
    void workerUsesOnlySnapshotsIncludingNegativeSectionsAndDragonParts() throws Exception {
        final LivingEntity source = mock(LivingEntity.class);
        final Entity hit = mock(Entity.class);
        final Entity touching = mock(Entity.class);
        final Entity part = mock(Entity.class);
        final ServerLevel world = mock(ServerLevel.class);
        final List<AsyncEntityCollisions.Body> bodies = List.of(
            new AsyncEntityCollisions.Body(source, BOX, 0, 0, 0),
            new AsyncEntityCollisions.Body(hit, new AABB(-2, -1, -2, 0, 1, 0), -1, -1, -1),
            new AsyncEntityCollisions.Body(touching, new AABB(1, 0, 0, 2, 1, 1), 0, 0, 0));
        final AsyncEntityCollisions.Snapshot snapshot = new AsyncEntityCollisions.Snapshot(world, 10, -4, 19, bodies,
            List.of(new AsyncEntityCollisions.Body(part, BOX, 0, 0, 0)), List.of(new AsyncEntityCollisions.Query(source, BOX)));
        final List<AsyncEntityCollisions.Result> results = FloriumScheduler.submit(
            () -> AsyncEntityCollisions.calculate(List.of(snapshot))).get(5, TimeUnit.SECONDS);
        assertEquals(List.of(hit, part), results.getFirst().candidates());
        assertEquals(10, results.getFirst().tick());
        verifyNoInteractions(source, hit, touching, part, world);
    }

    @Test
    void spatialIndexAgreesWithBruteForce() throws Exception {
        final LivingEntity source = mock(LivingEntity.class);
        final List<AsyncEntityCollisions.Body> bodies = new ArrayList<>();
        for (int i = -100; i <= 100; ++i) {
            final AABB box = new AABB(i * 4, 0, 0, i * 4 + 2, 2, 2);
            bodies.add(new AsyncEntityCollisions.Body(mock(Entity.class), box, (int)Math.floor(box.minX) >> 4, 0, 0));
        }
        final AABB queryBox = new AABB(-18, 0, -1, 18, 3, 3);
        final AsyncEntityCollisions.Snapshot snapshot = new AsyncEntityCollisions.Snapshot(null, 0, -4, 19,
            List.copyOf(bodies), List.of(), List.of(new AsyncEntityCollisions.Query(source, queryBox)));
        final List<Entity> expected = bodies.stream().filter(body -> body.box().intersects(queryBox))
            .map(AsyncEntityCollisions.Body::entity).toList();
        final List<Entity> actual = FloriumScheduler.submit(() -> AsyncEntityCollisions.calculate(List.of(snapshot)))
            .get(5, TimeUnit.SECONDS).getFirst().candidates();
        assertEquals(expected, actual);
    }

    @Test
    void concurrentQueueDoesNotLoseTasksAddedDuringFlush() {
        final AtomicInteger calls = new AtomicInteger();
        FloriumScheduler.run(() -> {
            calls.incrementAndGet();
            FloriumScheduler.run(calls::incrementAndGet);
        });
        FloriumScheduler.flushQueue();
        assertEquals(1, calls.get());
        FloriumScheduler.flushQueue();
        assertEquals(2, calls.get());
    }

    @Test
    void applicationRechecksLiveStateTeamRulesAndCollisionCap() throws Exception {
        final ServerLevel world = mock(ServerLevel.class);
        final LivingEntity source = mock(LivingEntity.class);
        final GameRules rules = mock(GameRules.class);
        final WorldConfiguration config = mock(WorldConfiguration.class);
        config.collisions = config.new Collisions();
        config.collisions.maxEntityCollisions = 1;
        when(world.paperConfig()).thenReturn(config);
        when(world.getGameRules()).thenReturn(rules);
        when(rules.get(GameRules.MAX_ENTITY_CRAMMING)).thenReturn(0);
        when(source.level()).thenReturn(world);
        when(source.getBoundingBox()).thenReturn(BOX);
        when(source.isPushable()).thenReturn(true);
        when(source.canCollideWithBukkit(any())).thenReturn(true);
        doCallRealMethod().when(source).florium$applyEntityCollisions(anyList());
        final List<Entity> candidates = new ArrayList<>();
        for (int i = 0; i < 7; ++i) {
            final Entity candidate = mock(Entity.class);
            when(candidate.level()).thenReturn(world);
            when(candidate.getBoundingBox()).thenReturn(BOX);
            when(candidate.isPushable()).thenReturn(true);
            when(candidate.canCollideWithBukkit(source)).thenReturn(true);
            candidates.add(candidate);
        }
        when(candidates.get(0).isRemoved()).thenReturn(true);
        when(candidates.get(1).level()).thenReturn(mock(ServerLevel.class));
        when(candidates.get(2).getBoundingBox()).thenReturn(BOX.move(100, 0, 0));
        final PlayerTeam noCollision = mock(PlayerTeam.class);
        when(noCollision.getCollisionRule()).thenReturn(Team.CollisionRule.NEVER);
        when(candidates.get(3).getTeam()).thenReturn(noCollision);
        when(candidates.get(4).canCollideWithBukkit(source)).thenReturn(false);
        final CompletableFuture<Void> applied = new CompletableFuture<>();
        new TickThread(() -> {
            try {
                source.florium$applyEntityCollisions(candidates);
                applied.complete(null);
            } catch (final Throwable throwable) {
                applied.completeExceptionally(throwable);
            }
        }, "Florium collision test tick").start();
        applied.get(5, TimeUnit.SECONDS);
        final Field count = Entity.class.getDeclaredField("numCollisions");
        count.setAccessible(true);
        assertEquals(1, count.getInt(source));
        for (int i = 0; i < candidates.size(); ++i) {
            assertEquals(i == 5 ? 1 : 0, count.getInt(candidates.get(i)));
        }
    }

    @Test
    void resultsAreAppliedOnTickThreadAndDuplicateRequestsAreMerged() throws Exception {
        final LivingEntity source = mock(LivingEntity.class);
        final Entity candidate = mock(Entity.class);
        final ServerLevel world = mock(ServerLevel.class);
        final MinecraftServer server = mock(MinecraftServer.class);
        when(world.getServer()).thenReturn(server);
        when(server.getTickCount()).thenReturn(10);
        when(world.getMinSectionY()).thenReturn(-4);
        when(world.getMaxSectionY()).thenReturn(19);
        when(source.level()).thenReturn(world);
        when(source.getBoundingBox()).thenReturn(BOX);
        when(candidate.getBoundingBox()).thenReturn(BOX);
        when(candidate.isPushable()).thenReturn(true);
        when(((ChunkSystemEntity)candidate).moonrise$getChunkStatus()).thenReturn(FullChunkStatus.FULL);
        final EntityLookup lookup = mock(EntityLookup.class);
        when(((ChunkSystemLevel)world).moonrise$getEntityLookup()).thenReturn(lookup);
        final ChunkEntitySlices chunk = new ChunkEntitySlices(world, 0, 0, FullChunkStatus.FULL, null, -4, 19);
        when(lookup.getChunk(0, 0)).thenReturn(chunk);
        org.junit.jupiter.api.Assertions.assertTrue(chunk.addEntity(candidate, 0));
        AsyncEntityCollisions.request(source);
        AsyncEntityCollisions.request(source);
        AsyncEntityCollisions.tick();
        awaitBatch();
        verify(source, never()).florium$applyEntityCollisions(anyList());
        AsyncEntityCollisions.tick();
        verify(source).florium$applyEntityCollisions(List.of(candidate));

        clearInvocations(source);
        AsyncEntityCollisions.request(source);
        AsyncEntityCollisions.tick();
        awaitBatch();
        when(server.getTickCount()).thenReturn(13); // Results older than two ticks must not affect physics.
        AsyncEntityCollisions.tick();
        verify(source, never()).florium$applyEntityCollisions(anyList());

        AsyncEntityCollisions.request(source);
        AsyncEntityCollisions.tick();
        awaitBatch();
        when(source.level()).thenReturn(mock(ServerLevel.class));
        AsyncEntityCollisions.tick();
        verify(source, never()).florium$applyEntityCollisions(anyList());

        when(source.level()).thenReturn(world);
        AsyncEntityCollisions.request(source);
        AsyncEntityCollisions.tick();
        awaitBatch();
        final NearbyPlayers nearby = mock(NearbyPlayers.class);
        when(world.moonrise$getNearbyPlayers()).thenReturn(nearby);
        when(nearby.getPlayersByBlock(0, 0, NearbyPlayers.NearbyMapType.GENERAL_REALLY_SMALL)).thenReturn(new ReferenceList<>());
        AsyncEntityCollisions.request(source);
        AsyncEntityCollisions.tick();
        verify(source).florium$pushEntitiesImmediately();
        verify(source, never()).florium$applyEntityCollisions(anyList()); // Do not apply the old background result twice.

    }

    @Test
    void playersAndNearbyMobsPushImmediatelyWithoutWorkerDelay() {
        final ServerPlayer player = mock(ServerPlayer.class);
        AsyncEntityCollisions.request(player);
        verify(player).florium$pushEntitiesImmediately();
        final ServerLevel world = mock(ServerLevel.class);
        final LivingEntity mob = mock(LivingEntity.class);
        final NearbyPlayers nearby = mock(NearbyPlayers.class);
        when(mob.level()).thenReturn(world);
        when(world.moonrise$getNearbyPlayers()).thenReturn(nearby);
        when(nearby.getPlayersByBlock(0, 0, NearbyPlayers.NearbyMapType.GENERAL_REALLY_SMALL)).thenReturn(new ReferenceList<>());
        AsyncEntityCollisions.request(mob);
        verify(mob).florium$pushEntitiesImmediately();
    }

    @Test
    void capturingLocalQueryDoesNotTraverseWholeWorld() {
        final ServerLevel world = mock(ServerLevel.class);
        final EntityLookup lookup = mock(EntityLookup.class);
        when(((ChunkSystemLevel)world).moonrise$getEntityLookup()).thenReturn(lookup);
        assertEquals(List.of(), AsyncEntityCollisions.captureEntities(world,
            List.of(new AsyncEntityCollisions.Query(mock(LivingEntity.class), BOX))));
        verify(world, never()).getAllEntities();
    }

    @Test
    void crowdResultsAreBoundedInsteadOfRetainingQuadraticCandidateLists() {
        final List<AsyncEntityCollisions.Body> bodies = new ArrayList<>();
        for (int i = 0; i < 5000; ++i) {
            bodies.add(new AsyncEntityCollisions.Body(null, BOX, 0, 0, 0));
        }
        final CollisionIndex index = CollisionIndex.fromBodies(bodies, List.of());
        index.build();
        org.junit.jupiter.api.Assertions.assertNull(index.query(null, BOX, -4, 19, 4096));
        assertEquals(5000, index.query(null, BOX, -4, 19, 5000).size());
    }

    @Test
    void parallelQueriesPreserveOrderAndNeverAccessLiveEntities() throws Exception {
        final LivingEntity source = mock(LivingEntity.class);
        final ServerLevel world = mock(ServerLevel.class);
        final List<AsyncEntityCollisions.Body> bodies = new ArrayList<>();
        final List<AsyncEntityCollisions.Query> queries = new ArrayList<>();
        for (int i = 0; i < 100; ++i) {
            bodies.add(new AsyncEntityCollisions.Body(null, BOX, 0, 0, 0));
        }
        for (int i = 0; i < 200; ++i) {
            queries.add(new AsyncEntityCollisions.Query(source, i % 2 == 0 ? BOX : BOX.move(100, 0, 0)));
        }
        final List<AsyncEntityCollisions.Snapshot> snapshots = List.of(new AsyncEntityCollisions.Snapshot(world, 10, -4, 19,
            bodies, List.of(), queries));
        final List<AsyncEntityCollisions.Result> expected = AsyncEntityCollisions.calculate(snapshots);
        final List<AsyncEntityCollisions.Result> actual = AsyncEntityCollisions.submit(snapshots).get(5, TimeUnit.SECONDS);
        assertEquals(expected, actual);
        verifyNoInteractions(source, world);
    }

    @Test
    void immediatePushingUsesNativeFilteredQueryWithoutAnotherCandidateList() throws Exception {
        final ServerLevel world = mock(ServerLevel.class);
        final LivingEntity source = mock(LivingEntity.class);
        final GameRules rules = mock(GameRules.class);
        final WorldConfiguration config = mock(WorldConfiguration.class);
        config.collisions = config.new Collisions();
        when(world.paperConfig()).thenReturn(config);
        when(world.getGameRules()).thenReturn(rules);
        when(rules.get(GameRules.MAX_ENTITY_CRAMMING)).thenReturn(0);
        when(source.level()).thenReturn(world);
        when(source.getBoundingBox()).thenReturn(BOX);
        when(source.isPushable()).thenReturn(true);
        when(world.getPushableEntities(source, BOX)).thenReturn(List.of());
        doCallRealMethod().when(source).florium$pushEntitiesImmediately();
        AsyncPathfindingTest.onTick(() -> {
            source.florium$pushEntitiesImmediately();
            return null;
        });
        verify(world).getPushableEntities(source, BOX);
        verify(source, never()).florium$applyEntityCollisions(anyList());
    }

    private static void awaitBatch() throws Exception {
        final Field field = AsyncEntityCollisions.class.getDeclaredField("inFlight");
        field.setAccessible(true);
        final CompletableFuture<?> future = (CompletableFuture<?>)field.get(null);
        assertFalse(future.isCancelled());
        future.get(5, TimeUnit.SECONDS);
    }
}
