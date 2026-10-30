package ru.florium;

import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity;
import com.mojang.logging.LogUtils;
import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

final class AsyncEntityCollisions {
    // All state below belongs to the server thread; workers receive immutable snapshots only.
    private static final Set<LivingEntity> PENDING = new LinkedHashSet<>();
    private static CompletableFuture<List<Result>> inFlight;
    private static final int MAX_RESULT_AGE_TICKS = 2;
    private static final int MAX_CAPTURE_CHUNKS = 4096;
    private static final int MAX_CANDIDATES_PER_QUERY = 4096;
    private static final int MAX_CANDIDATES_PER_BATCH = 262144;

    private AsyncEntityCollisions() {
    }

    static void request(final LivingEntity entity) {
        if (requiresImmediate(entity)) {
            PENDING.remove(entity);
            entity.florium$pushEntitiesImmediately();
        } else {
            PENDING.add(entity);
        }
    }

    static boolean requiresImmediate(final LivingEntity entity) {
        if (entity instanceof Player) {
            return true;
        }
        if (entity.level() instanceof ServerLevel world) {
            final NearbyPlayers nearby = world.moonrise$getNearbyPlayers();
            return nearby != null && nearby.getPlayersByBlock(entity.getBlockX(), entity.getBlockZ(),
                NearbyPlayers.NearbyMapType.GENERAL_REALLY_SMALL) != null;
        }
        return false;
    }

    static void tick() {
        if (inFlight != null) {
            if (!inFlight.isDone()) {
                // Keep only the latest request per entity while the single batch is running.
                PENDING.removeIf(entity -> entity.isRemoved() || requiresImmediate(entity));
                return;
            }
            final CompletableFuture<List<Result>> completed = inFlight;
            inFlight = null;
            try {
                for (final Result result : completed.join()) {
                    if (!result.source().isRemoved() && result.source().level() == result.world() && !requiresImmediate(result.source())
                        && result.world().getServer().getTickCount() - result.tick() <= MAX_RESULT_AGE_TICKS) {
                        if (result.candidates() == null) {
                            result.source().florium$pushEntitiesImmediately();
                        } else {
                            result.source().florium$applyEntityCollisions(result.candidates());
                        }
                    }
                }
            } catch (final CompletionException exception) {
                LogUtils.getLogger().error("Florium collision calculation failed", exception.getCause());
            }
        }
        if (PENDING.isEmpty()) {
            return;
        }

        final Map<ServerLevel, List<Query>> queries = new LinkedHashMap<>();
        for (final LivingEntity source : PENDING) {
            if (!source.isRemoved() && source.level() instanceof ServerLevel world) {
                queries.computeIfAbsent(world, unused -> new ArrayList<>()).add(new Query(source, source.getBoundingBox()));
            }
        }
        PENDING.clear();
        final List<Snapshot> snapshots = new ArrayList<>(queries.size());
        for (final Map.Entry<ServerLevel, List<Query>> entry : queries.entrySet()) {
            final ServerLevel world = entry.getKey();
            final List<Entity> entities = captureEntities(world, entry.getValue());
            snapshots.add(new Snapshot(world, world.getServer().getTickCount(), WorldUtil.getMinSection(world),
                WorldUtil.getMaxSection(world), CollisionIndex.capture(entities, new ArrayList<>(world.dragonParts())), List.copyOf(entry.getValue())));
        }
        if (!snapshots.isEmpty()) {
            inFlight = submit(snapshots);
        }
    }

    static List<Entity> captureEntities(final ServerLevel world, final List<Query> queries) {
        final LongOpenHashSet chunks = new LongOpenHashSet();
        boolean wholeWorld = false;
        for (final Query query : queries) {
            final AABB box = query.box();
            final int minX = (Mth.floor(box.minX) - 2) >> 4;
            final int maxX = (Mth.floor(box.maxX) + 2) >> 4;
            final int minZ = (Mth.floor(box.minZ) - 2) >> 4;
            final int maxZ = (Mth.floor(box.maxZ) + 2) >> 4;
            if (((double)maxX - minX + 1) * ((double)maxZ - minZ + 1) > MAX_CAPTURE_CHUNKS) {
                wholeWorld = true;
                break;
            }
            for (int z = minZ; z <= maxZ; ++z) {
                for (int x = minX; x <= maxX; ++x) {
                    chunks.add(ChunkPos.pack(x, z));
                }
            }
            if (chunks.size() > MAX_CAPTURE_CHUNKS) {
                wholeWorld = true;
                break;
            }
        }
        final List<Entity> entities = new ArrayList<>();
        final java.util.function.Consumer<Entity> collect = entity -> {
            final FullChunkStatus status = ((ChunkSystemEntity)entity).moonrise$getChunkStatus();
            if (!entity.isRemoved() && status != null && status.isOrAfter(FullChunkStatus.FULL) && entity.isPushable()) {
                entities.add(entity);
            }
        };
        if (wholeWorld) {
            world.getAllEntities().forEach(collect);
        } else {
            final ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup lookup = ((ChunkSystemLevel)world).moonrise$getEntityLookup();
            for (final long key : chunks) {
                final ChunkEntitySlices chunk = lookup.getChunk(ChunkPos.getX(key), ChunkPos.getZ(key));
                if (chunk != null && chunk.status.isOrAfter(FullChunkStatus.FULL)) {
                    chunk.florium$forEachEntity(collect);
                }
            }
        }
        return entities;
    }

    static CompletableFuture<List<Result>> submit(final List<Snapshot> snapshots) {
        final int queryCount = snapshots.stream().mapToInt(snapshot -> snapshot.queries().size()).sum();
        final int workers = Math.min(4, Math.max(1, Runtime.getRuntime().availableProcessors() - 1));
        if (queryCount < 128 || workers == 1) {
            return FloriumScheduler.submit(() -> calculate(snapshots));
        }
        // Build once, then publish the read-only index to a bounded number of workers.
        return FloriumScheduler.submit(() -> {
            for (final Snapshot snapshot : snapshots) {
                snapshot.index().build();
            }
            return true;
        }).thenCompose(unused -> {
            final Result[] ordered = new Result[queryCount];
            final java.util.concurrent.atomic.AtomicInteger remaining = new java.util.concurrent.atomic.AtomicInteger(MAX_CANDIDATES_PER_BATCH);
            final List<CompletableFuture<Void>> tasks = new ArrayList<>(workers);
            for (int worker = 0; worker < workers; ++worker) {
                final int offset = worker;
                tasks.add(FloriumScheduler.submit(() -> {
                    int ordinal = 0;
                    for (final Snapshot snapshot : snapshots) {
                        for (final Query query : snapshot.queries()) {
                            final int position = ordinal++;
                            if (position % workers != offset) {
                                continue;
                            }
                            if (Thread.currentThread().isInterrupted()) {
                                throw new java.util.concurrent.CancellationException();
                            }
                            List<Entity> candidates = snapshot.index().query(query.source(), query.box(), snapshot.minSection(),
                                snapshot.maxSection(), Math.min(MAX_CANDIDATES_PER_QUERY, Math.max(0, remaining.get())));
                            if (candidates != null) {
                                final int count = candidates.size();
                                int available;
                                do {
                                    available = remaining.get();
                                    if (available < count) {
                                        candidates = null;
                                        break;
                                    }
                                } while (!remaining.compareAndSet(available, available - count));
                            }
                            ordered[position] = new Result(query.source(), snapshot.world(), snapshot.tick(), candidates);
                        }
                    }
                    return (Void)null;
                }));
            }
            return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new)).thenApply(done -> List.of(ordered));
        });
    }

    static List<Result> calculate(final List<Snapshot> snapshots) {
        final List<Result> results = new ArrayList<>();
        int remaining = MAX_CANDIDATES_PER_BATCH;
        for (final Snapshot snapshot : snapshots) {
            snapshot.index().build();
            for (final Query query : snapshot.queries()) {
                if (Thread.currentThread().isInterrupted()) {
                    return List.of();
                }
                final List<Entity> candidates = snapshot.index().query(query.source(), query.box(), snapshot.minSection(),
                    snapshot.maxSection(), Math.min(MAX_CANDIDATES_PER_QUERY, remaining));
                if (candidates != null) {
                    remaining -= candidates.size();
                }
                results.add(new Result(query.source(), snapshot.world(), snapshot.tick(), candidates));
            }
        }
        return List.copyOf(results);
    }

    static void shutdown() {
        PENDING.clear();
        if (inFlight != null) {
            inFlight.cancel(false);
            inFlight = null;
        }
    }

    record Body(Entity entity, AABB box, int x, int y, int z) {}
    record Query(LivingEntity source, AABB box) {}
    record Snapshot(ServerLevel world, int tick, int minSection, int maxSection, CollisionIndex index, List<Query> queries) {
        Snapshot(final ServerLevel world, final int tick, final int minSection, final int maxSection,
                 final List<Body> bodies, final List<Body> parts, final List<Query> queries) {
            this(world, tick, minSection, maxSection, CollisionIndex.fromBodies(bodies, parts), List.copyOf(queries));
        }
    }
    record Result(LivingEntity source, ServerLevel world, int tick, List<Entity> candidates) {}
}
