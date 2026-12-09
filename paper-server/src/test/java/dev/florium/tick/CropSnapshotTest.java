package dev.florium.tick;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;
import org.spigotmc.SpigotWorldConfig;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@Normal
class CropSnapshotTest {
    @Test
    void staleTargetsAreDiscardedWithoutWorkerWorldAccess() throws Exception {
        try (Fixture fixture = new Fixture()) {
            assertTrue(fixture.crops.queue(fixture.target, fixture.pos, fixture.random));
            fixture.target = Blocks.AIR.defaultBlockState();
            fixture.crops.finish();
            fixture.events.verifyNoInteractions();
        }
    }

    @Test
    void growthAndItsBukkitCallbackAreCommittedOnTheOwnerInTheCurrentPhase() throws Exception {
        try (Fixture fixture = new Fixture()) {
            assertTrue(fixture.crops.queue(fixture.target, fixture.pos, fixture.random));
            fixture.events.verifyNoInteractions();
            fixture.crops.finish();
            fixture.events.verify(() -> CraftEventFactory.handleBlockGrowEvent(eq(fixture.world), eq(fixture.pos), any(BlockState.class), anyInt()));
        }
    }

    @Test
    void unloadedNeighborsFallBackWithoutLoadingChunksOrFiringEvents() throws Exception {
        try (Fixture fixture = new Fixture()) {
            when(fixture.world.getBlockStateIfLoaded(any(BlockPos.class))).thenReturn(null);
            assertFalse(fixture.crops.queue(fixture.target, fixture.pos, fixture.random));
            fixture.crops.finish();
            fixture.events.verifyNoInteractions();
        }
    }

    @Test
    void changedGrowthModifiersAreRecheckedBeforeCommit() throws Exception {
        try (Fixture fixture = new Fixture()) {
            assertTrue(fixture.crops.queue(fixture.target, fixture.pos, fixture.random));
            fixture.config.wheatModifier = 0;
            fixture.crops.finish();
            fixture.events.verifyNoInteractions();
        }
    }

    @Test
    void workersCannotCaptureLiveWorldInputs() throws Exception {
        try (Fixture fixture = new Fixture()) {
            clearInvocations(fixture.world);
            java.util.concurrent.CompletableFuture<Integer> work = fixture.coordinator.submit(VerticalTickCoordinator.Lane.GENERAL, () -> {
                assertThrows(IllegalStateException.class, () -> fixture.crops.queue(fixture.target, fixture.pos, fixture.random));
                return 1;
            });
            assertEquals(1, fixture.coordinator.await(work.orTimeout(3, java.util.concurrent.TimeUnit.SECONDS)));
            verifyNoInteractions(fixture.world);
        }
    }

    private static final class Fixture implements AutoCloseable {
        final Thread owner = Thread.currentThread();
        final VerticalTickCoordinator coordinator = new VerticalTickCoordinator(this.owner);
        final ServerLevel world = mock(ServerLevel.class);
        final SpigotWorldConfig config = mock(SpigotWorldConfig.class);
        final BlockPos pos = new BlockPos(0, 64, 0);
        final RandomSource random = mock(RandomSource.class);
        final org.mockito.MockedStatic<CraftEventFactory> events = mockStatic(CraftEventFactory.class);
        final AsyncCropTicks crops;
        BlockState target = Blocks.WHEAT.defaultBlockState();

        Fixture() throws Exception {
            this.config.wheatModifier = 100;
            java.lang.reflect.Field field = Level.class.getDeclaredField("spigotConfig");
            field.setAccessible(true);
            field.set(this.world, this.config);
            when(this.random.nextFloat()).thenReturn(0.0F);
            when(this.world.getRawBrightness(any(BlockPos.class), anyInt())).thenAnswer(call -> {
                assertSame(this.owner, Thread.currentThread());
                return 15;
            });
            when(this.world.getBlockStateIfLoaded(any(BlockPos.class))).thenAnswer(call -> {
                assertSame(this.owner, Thread.currentThread(), "A worker touched the live world");
                BlockPos at = call.getArgument(0);
                return at.equals(this.pos) ? this.target : Blocks.AIR.defaultBlockState();
            });
            this.events.when(() -> CraftEventFactory.handleBlockGrowEvent(any(), any(), any(), anyInt())).thenAnswer(call -> {
                assertSame(this.owner, Thread.currentThread());
                return true;
            });
            this.crops = new AsyncCropTicks(this.world, this.coordinator);
        }

        @Override public void close() {
            this.coordinator.close();
            this.events.close();
        }
    }
}
