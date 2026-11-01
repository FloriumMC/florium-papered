package io.papermc.paper.collisions;

import ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Normal
class EntityCollisionQueryTest {

    private static final AABB BOX = new AABB(0, -16, 0, 16, 32, 16);

    private final Level world = mock(Level.class);
    private final ChunkEntitySlices slices = new ChunkEntitySlices(this.world, 0, 0, FullChunkStatus.FULL, null, -4, 19);
    private int nextId;

    private Entity entity(final AABB box, final boolean hard) {
        final Entity entity = mock(Entity.class);
        when(entity.getId()).thenReturn(this.nextId++);
        when(entity.getBoundingBox()).thenReturn(box);
        when(((ChunkSystemEntity) entity).moonrise$isHardColliding()).thenReturn(hard);
        when(entity.canBeCollidedWith(null)).thenReturn(true);
        assertTrue(this.slices.addEntity(entity, (int) Math.floor(box.minY) >> 4));
        return entity;
    }

    private void useSlices() {
        final EntityLookup lookup = mock(EntityLookup.class);
        when(((ChunkSystemLevel) this.world).moonrise$getEntityLookup()).thenReturn(lookup);
        when(lookup.getEntitiesUntil(any(), any(), any(), anyBoolean())).thenAnswer(invocation ->
            this.slices.getEntitiesUntil(invocation.getArgument(0), invocation.getArgument(1),
                invocation.getArgument(2), invocation.getArgument(3)));
    }

    @Test
    void visitorMatchesExistingQueriesAcrossSections() {
        final Entity except = this.entity(new AABB(1, -1, 1, 2, 1, 2), true);
        this.entity(new AABB(2, 0, 2, 3, 1, 3), false);
        this.entity(new AABB(3, 16, 3, 4, 17, 4), true);
        this.entity(new AABB(16, 0, 0, 17, 1, 1), true); // Touching is not intersection.
        for (final boolean hardOnly : new boolean[]{false, true}) {
            final List<Entity> expected = new ArrayList<>();
            if (hardOnly) {
                this.slices.getHardCollidingEntities(except, BOX, expected, null);
            } else {
                this.slices.getEntities(except, BOX, expected, null);
            }
            final List<Entity> actual = new ArrayList<>();
            assertFalse(this.slices.getEntitiesUntil(except, BOX, entity -> {
                actual.add(entity);
                return false;
            }, hardOnly));
            assertEquals(expected, actual);
        }
    }

    @Test
    void checkOnlyStopsBeforeLaterSectionsAndAcceptsNullOutput() {
        this.useSlices();
        final Entity first = this.entity(new AABB(1, -1, 1, 2, 1, 2), true);
        final Entity later = this.entity(new AABB(1, 16, 1, 2, 17, 2), true);
        clearInvocations(first, later);
        assertTrue(CollisionUtil.getEntityHardCollisions(this.world, null, BOX, null,
            CollisionUtil.COLLISION_FLAG_CHECK_ONLY, null));
        verify(first).canBeCollidedWith(null);
        verify(later, never()).getBoundingBox();
    }

    @Test
    void collectsOnlyCollidableNonSpectatorsAndPreservesExistingOutput() {
        this.useSlices();
        final Entity hit = this.entity(new AABB(1, 0, 1, 2, 1, 2), true);
        this.entity(new AABB(2, 0, 2, 3, 1, 3), false);
        final Entity spectator = this.entity(new AABB(3, 0, 3, 4, 1, 4), true);
        when(spectator.isSpectator()).thenReturn(true);
        final Entity rejected = this.entity(new AABB(4, 0, 4, 5, 1, 5), true);
        final Entity nonCollidable = this.entity(new AABB(5, 0, 5, 6, 1, 6), true);
        when(nonCollidable.canBeCollidedWith(null)).thenReturn(false);
        this.entity(new AABB(16 - CollisionUtil.COLLISION_EPSILON / 2, 0, 0, 17, 1, 1), true);
        final List<AABB> output = new ArrayList<>(List.of(BOX));
        assertTrue(CollisionUtil.getEntityHardCollisions(this.world, null, BOX, output, 0, entity -> entity != rejected));
        assertEquals(List.of(BOX, hit.getBoundingBox()), output);
        assertFalse(CollisionUtil.getEntityHardCollisions(this.world, null, BOX, output, 0, entity -> false));
        assertEquals(2, output.size());
    }

    @Test
    void hardColliderQueriesSoftEntitiesAndDragonParts() {
        this.useSlices();
        final Entity source = this.entity(new AABB(1, 0, 1, 2, 1, 2), true);
        final Entity soft = this.entity(new AABB(2, 0, 2, 3, 1, 3), false);
        when(source.canCollideWith(soft)).thenReturn(true);
        final EnderDragonPart part = mock(EnderDragonPart.class);
        when(part.getBoundingBox()).thenReturn(new AABB(3, 0, 3, 4, 1, 4));
        when(source.canCollideWith(part)).thenReturn(true);
        when(this.world.dragonParts()).thenReturn(List.of(part));
        final List<AABB> output = new ArrayList<>();
        assertTrue(CollisionUtil.getEntityHardCollisions(this.world, source, BOX, output, 0, null));
        assertEquals(List.of(soft.getBoundingBox(), part.getBoundingBox()), output);
        final Predicate<Entity> onlyParts = entity -> entity == part;
        assertTrue(CollisionUtil.getEntityHardCollisions(this.world, source, BOX, null,
            CollisionUtil.COLLISION_FLAG_CHECK_ONLY, onlyParts));
    }
}
