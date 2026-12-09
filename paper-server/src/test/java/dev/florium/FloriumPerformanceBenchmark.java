package dev.florium;

import com.sun.management.ThreadMXBean;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.LongSupplier;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.phys.AABB;

/** Repeatable synthetic comparisons, not a server throughput or latency claim. */
public final class FloriumPerformanceBenchmark {
    private static volatile long sink;
    private static final int SAMPLES = 9;
    private static final ThreadMXBean ALLOCATIONS = (ThreadMXBean)ManagementFactory.getThreadMXBean();

    private FloriumPerformanceBenchmark() {
    }

    public static void main(final String[] args) {
        if (ALLOCATIONS.isThreadAllocatedMemorySupported()) {
            ALLOCATIONS.setThreadAllocatedMemoryEnabled(true);
        }
        System.out.println("Synthetic Florium benchmark, Java " + System.getProperty("java.version"));
        compareCollisions("sparse: 20000 bodies, 2000 queries", 20000, 2000, false);
        compareCollisions("crowd: 1000 bodies, 1000 queries", 1000, 1000, true);
        final PalettedContainer<Integer> source = PalettedSnapshotCacheTest.palette();
        for (int i = 0; i < 4096; ++i) {
            source.set(i, i & 15);
        }
        final PalettedContainer<Integer> retainedSnapshot = source.florium$readSnapshot();
        compare("unchanged palette, 5000 copies/readers", () -> {
            long result = 0;
            for (int i = 0; i < 5000; ++i) {
                result += source.copy().get(i & 4095);
            }
            return result;
        }, () -> {
            long result = 0;
            for (int i = 0; i < 5000; ++i) {
                result += source.florium$readSnapshot().get(i & 4095);
            }
            return result;
        });
        sink += retainedSnapshot.get(0);
    }

    private static void compareCollisions(final String name, final int count, final int queryCount, final boolean crowded) {
        final Random random = new Random(7319);
        final List<AsyncEntityCollisions.Body> bodies = new ArrayList<>();
        final List<AABB> queries = new ArrayList<>();
        for (int i = 0; i < count; ++i) {
            final double x = crowded ? 0 : random.nextDouble() * 2048 - 1024;
            final double y = crowded ? 0 : random.nextDouble() * 64;
            final double z = crowded ? 0 : random.nextDouble() * 2048 - 1024;
            bodies.add(new AsyncEntityCollisions.Body(null, new AABB(x, y, z, x + 0.6, y + 1.8, z + 0.6),
                Mth.floor(x) >> 4, Mth.floor(y) >> 4, Mth.floor(z) >> 4));
        }
        for (int i = 0; i < queryCount; ++i) {
            queries.add(bodies.get(random.nextInt(count)).box().inflate(0.1));
        }
        compare(name, () -> reference(bodies, queries), () -> {
            final CollisionIndex index = CollisionIndex.fromBodies(bodies, List.of());
            index.build();
            long result = 0;
            for (final AABB box : queries) {
                result += index.query(null, box, -4, 19, Integer.MAX_VALUE).size();
            }
            return result;
        });
    }

    private static long reference(final List<AsyncEntityCollisions.Body> bodies, final List<AABB> queries) {
        final Long2ObjectOpenHashMap<List<AsyncEntityCollisions.Body>> sections = new Long2ObjectOpenHashMap<>();
        for (final AsyncEntityCollisions.Body body : bodies) {
            sections.computeIfAbsent(SectionPos.asLong(body.x(), body.y(), body.z()), unused -> new ArrayList<>()).add(body);
        }
        long result = 0;
        for (final AABB box : queries) {
            final List<AsyncEntityCollisions.Body> hits = new ArrayList<>();
            final int minX = (Mth.floor(box.minX) - 2) >> 4;
            final int maxX = (Mth.floor(box.maxX) + 2) >> 4;
            final int minZ = (Mth.floor(box.minZ) - 2) >> 4;
            final int maxZ = (Mth.floor(box.maxZ) + 2) >> 4;
            final int minY = Mth.clamp(Mth.floor(box.minY - 4) >> 4, -4, 19);
            final int maxY = Mth.clamp(Mth.floor(box.maxY) >> 4, -4, 19);
            for (int z = minZ; z <= maxZ; ++z) {
                for (int x = minX; x <= maxX; ++x) {
                    for (int y = minY; y <= maxY; ++y) {
                        final List<AsyncEntityCollisions.Body> section = sections.get(SectionPos.asLong(x, y, z));
                        if (section != null) {
                            for (final AsyncEntityCollisions.Body body : section) {
                                if (body.box().intersects(box)) {
                                    hits.add(body);
                                }
                            }
                        }
                    }
                }
            }
            result += List.copyOf(hits).size();
        }
        return result;
    }

    private static void compare(final String name, final LongSupplier baseline, final LongSupplier optimized) {
        if (baseline.getAsLong() != optimized.getAsLong()) {
            throw new AssertionError("Different query results: " + name);
        }
        for (int i = 0; i < 6; ++i) {
            sink += baseline.getAsLong();
            sink += optimized.getAsLong();
        }
        final long[][] times = {new long[SAMPLES], new long[SAMPLES]};
        final long[][] allocations = {new long[SAMPLES], new long[SAMPLES]};
        for (int i = 0; i < SAMPLES; ++i) {
            for (int order = 0; order < 2; ++order) {
                final int variant = (i + order) & 1;
                final long bytes = allocated();
                final long start = System.nanoTime();
                sink += (variant == 0 ? baseline : optimized).getAsLong();
                times[variant][i] = System.nanoTime() - start;
                allocations[variant][i] = allocated() - bytes;
            }
        }
        for (int i = 0; i < 2; ++i) {
            Arrays.sort(times[i]);
            Arrays.sort(allocations[i]);
        }
        System.out.printf(Locale.ROOT, "%s%n  baseline: %.3f ms, %.3f MiB allocated%n  optimized: %.3f ms, %.3f MiB allocated%n",
            name, times[0][SAMPLES / 2] / 1e6, allocations[0][SAMPLES / 2] / 1048576.0,
            times[1][SAMPLES / 2] / 1e6, allocations[1][SAMPLES / 2] / 1048576.0);
    }

    private static long allocated() {
        return ALLOCATIONS.isThreadAllocatedMemorySupported() ? ALLOCATIONS.getThreadAllocatedBytes(Thread.currentThread().threadId()) : 0;
    }
}
