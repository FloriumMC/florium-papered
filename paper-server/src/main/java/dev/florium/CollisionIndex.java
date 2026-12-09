package dev.florium;

import ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.AbstractList;
import java.util.List;
import java.util.RandomAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/** Captured geometry and opaque entity handles. Querying never calls entity methods. */
final class CollisionIndex {
    private final Entity[] entities;
    private final double[] boxes;
    private final long[] sections;
    private final int[] next;
    private final int indexedCount;
    private final Long2IntOpenHashMap heads;

    private CollisionIndex(final int count, final int indexedCount) {
        this.entities = new Entity[count];
        this.boxes = new double[count * 6];
        this.sections = new long[indexedCount];
        this.next = new int[indexedCount];
        this.indexedCount = indexedCount;
        this.heads = new Long2IntOpenHashMap();
        this.heads.defaultReturnValue(-1);
    }

    static CollisionIndex capture(final List<Entity> entities, final List<? extends Entity> parts) {
        final CollisionIndex index = new CollisionIndex(entities.size() + parts.size(), entities.size());
        for (int i = 0; i < entities.size(); ++i) {
            final Entity entity = entities.get(i);
            final ChunkSystemEntity chunkEntity = (ChunkSystemEntity)entity;
            index.set(i, entity, entity.getBoundingBox());
            index.sections[i] = SectionPos.asLong(chunkEntity.moonrise$getSectionX(), chunkEntity.moonrise$getSectionY(), chunkEntity.moonrise$getSectionZ());
        }
        for (int i = 0; i < parts.size(); ++i) {
            final Entity part = parts.get(i);
            index.set(entities.size() + i, part, part.getBoundingBox());
        }
        return index;
    }

    static CollisionIndex fromBodies(final List<AsyncEntityCollisions.Body> bodies, final List<AsyncEntityCollisions.Body> parts) {
        final CollisionIndex index = new CollisionIndex(bodies.size() + parts.size(), bodies.size());
        for (int i = 0; i < bodies.size(); ++i) {
            final AsyncEntityCollisions.Body body = bodies.get(i);
            index.set(i, body.entity(), body.box());
            index.sections[i] = SectionPos.asLong(body.x(), body.y(), body.z());
        }
        for (int i = 0; i < parts.size(); ++i) {
            final AsyncEntityCollisions.Body part = parts.get(i);
            index.set(bodies.size() + i, part.entity(), part.box());
        }
        return index;
    }

    private void set(final int index, final Entity entity, final AABB box) {
        this.entities[index] = entity;
        final int offset = index * 6;
        this.boxes[offset] = box.minX;
        this.boxes[offset + 1] = box.minY;
        this.boxes[offset + 2] = box.minZ;
        this.boxes[offset + 3] = box.maxX;
        this.boxes[offset + 4] = box.maxY;
        this.boxes[offset + 5] = box.maxZ;
    }

    void build() {
        this.heads.clear();
        // Reverse insertion keeps snapshot order within each section without per-section lists.
        for (int i = this.indexedCount - 1; i >= 0; --i) {
            this.next[i] = this.heads.put(this.sections[i], i);
        }
    }

    /** Null means the result exceeds the memory budget and needs a synchronous query. */
    List<Entity> query(final Entity except, final AABB box, final int worldMinSection, final int worldMaxSection, final int limit) {
        final int minX = (Mth.floor(box.minX) - 2) >> 4;
        final int maxX = (Mth.floor(box.maxX) + 2) >> 4;
        final int minZ = (Mth.floor(box.minZ) - 2) >> 4;
        final int maxZ = (Mth.floor(box.maxZ) + 2) >> 4;
        final int minY = Mth.clamp(Mth.floor(box.minY - 4) >> 4, worldMinSection, worldMaxSection);
        final int maxY = Mth.clamp(Mth.floor(box.maxY) >> 4, worldMinSection, worldMaxSection);
        final IntArrayList hits = new IntArrayList();
        final double volume = ((double)maxX - minX + 1) * ((double)maxZ - minZ + 1) * (maxY - minY + 1);
        if (volume > this.indexedCount) {
            for (int i = 0; i < this.indexedCount; ++i) {
                final long section = this.sections[i];
                if (SectionPos.x(section) >= minX && SectionPos.x(section) <= maxX
                    && SectionPos.y(section) >= minY && SectionPos.y(section) <= maxY
                    && SectionPos.z(section) >= minZ && SectionPos.z(section) <= maxZ) {
                    if (!this.collect(i, except, box, hits, limit)) {
                        return null;
                    }
                }
            }
        } else {
            for (int z = minZ; z <= maxZ; ++z) {
                for (int x = minX; x <= maxX; ++x) {
                    for (int y = minY; y <= maxY; ++y) {
                        for (int i = this.heads.get(SectionPos.asLong(x, y, z)); i != -1; i = this.next[i]) {
                            if (!this.collect(i, except, box, hits, limit)) {
                                return null;
                            }
                        }
                    }
                }
            }
        }
        for (int i = this.indexedCount; i < this.entities.length; ++i) {
            if (!this.collect(i, except, box, hits, limit)) {
                return null;
            }
        }
        return hits.isEmpty() ? List.of() : new Candidates(this.entities, hits.toIntArray());
    }

    private boolean collect(final int index, final Entity except, final AABB box, final IntArrayList hits, final int limit) {
        final int offset = index * 6;
        if ((except == null || this.entities[index] != except) && this.boxes[offset] < box.maxX && this.boxes[offset + 3] > box.minX
            && this.boxes[offset + 1] < box.maxY && this.boxes[offset + 4] > box.minY
            && this.boxes[offset + 2] < box.maxZ && this.boxes[offset + 5] > box.minZ) {
            if (hits.size() >= limit) {
                return false;
            }
            hits.add(index);
        }
        return true;
    }

    private static final class Candidates extends AbstractList<Entity> implements RandomAccess {
        private final Entity[] entities;
        private final int[] indices;

        private Candidates(final Entity[] entities, final int[] indices) {
            this.entities = entities;
            this.indices = indices;
        }

        @Override public Entity get(final int index) { return this.entities[this.indices[index]]; }
        @Override public int size() { return this.indices.length; }
    }
}
