package dev.florium.tick;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.phys.Vec3;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@Normal
class ExplosionSnapshotTest {
    private static final BlockPos CENTER = new BlockPos(8, 72, 8);
    private static final LevelHeightAccessor HEIGHT = LevelHeightAccessor.create(64, 16);

    @Test
    void plansFromCopiedPalettesAndCommitsOnTheOwner() {
        try (Fixture fixture = new Fixture(); var ticks = mockStatic(VerticalTicks.class)) {
            ticks.when(() -> VerticalTicks.get(Thread.currentThread())).thenReturn(fixture.coordinator);
            ServerExplosion explosion = fixture.explosion();
            ServerExplosion.BlockPlan plan = explosion.planBlocks();
            assertNotNull(plan);
            assertEquals(1, explosion.explode(plan));
            verify(fixture.world, never()).getChunk(anyInt(), anyInt());
        }
    }

    @Test
    void retriesWithLiveBlocksWhenAnEarlierExplosionChangesTheSection() {
        try (Fixture fixture = new Fixture(); var ticks = mockStatic(VerticalTicks.class)) {
            ticks.when(() -> VerticalTicks.get(Thread.currentThread())).thenReturn(fixture.coordinator);
            ServerExplosion explosion = fixture.explosion();
            ServerExplosion.BlockPlan plan = explosion.planBlocks();
            assertNotNull(plan);
            fixture.section.setBlockState(8, 8, 8, Blocks.OBSIDIAN.defaultBlockState());
            assertEquals(0, explosion.explode(plan));
            verify(fixture.world).getChunk(0, 0);
        }
    }

    @Test
    void unloadedSectionsFallBackWithoutLoadingChunksDuringCapture() {
        try (Fixture fixture = new Fixture()) {
            when(fixture.chunks.getChunkAtIfLoadedImmediately(0, 0)).thenReturn(null);
            assertNull(fixture.explosion().planBlocks());
            verify(fixture.world, never()).getChunk(anyInt(), anyInt());
        }
    }

    private static final class Fixture implements AutoCloseable {
        final VerticalTickCoordinator coordinator = new VerticalTickCoordinator(Thread.currentThread());
        final ServerLevel world = mock(ServerLevel.class);
        final ServerChunkCache chunks = mock(ServerChunkCache.class);
        final LevelChunkSection section = new LevelChunkSection(
            new PalettedContainer<>(Blocks.AIR.defaultBlockState(), Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY), null),
            new PalettedContainer<>(Holder.direct(mock(Biome.class)), Strategy.createForBiomes(new IdMapper<>()), null)
        );

        Fixture() {
            Thread owner = Thread.currentThread();
            MinecraftServer server = mock(MinecraftServer.class);
            LevelChunk chunk = mock(LevelChunk.class);
            RandomSource random = RandomSource.create(42L);
            this.section.setBlockState(8, 8, 8, Blocks.DIRT.defaultBlockState());
            when(server.getRunningThread()).thenReturn(owner);
            when(this.world.getServer()).thenReturn(server);
            when(this.world.getMinY()).thenReturn(HEIGHT.getMinY());
            when(this.world.getMaxY()).thenReturn(HEIGHT.getMaxY());
            when(this.world.getHeight()).thenReturn(HEIGHT.getHeight());
            when(this.world.getChunkSource()).thenReturn(this.chunks);
            when(this.world.getRandom()).thenReturn(random);
            when(this.world.isInWorldBounds(any())).thenAnswer(call -> {
                assertSame(owner, Thread.currentThread());
                return call.<BlockPos>getArgument(0).isInsideBuildHeightAndWorldBoundsHorizontal(HEIGHT);
            });
            when(this.chunks.getChunkAtIfLoadedImmediately(0, 0)).thenReturn(chunk);
            when(chunk.getSection(0)).thenReturn(this.section);
            when(chunk.moonrise$getBlock(anyInt(), anyInt(), anyInt())).thenAnswer(call -> this.section.getBlockState(
                call.<Integer>getArgument(0) & 15, call.<Integer>getArgument(1) & 15, call.<Integer>getArgument(2) & 15
            ));
            when(this.world.getChunk(0, 0)).thenReturn(chunk);
        }

        ServerExplosion explosion() {
            return new ServerExplosion(this.world, null, mock(DamageSource.class), null, Vec3.atCenterOf(CENTER), 3.0F, false, Explosion.BlockInteraction.KEEP);
        }

        @Override
        public void close() {
            this.coordinator.close();
        }
    }
}
