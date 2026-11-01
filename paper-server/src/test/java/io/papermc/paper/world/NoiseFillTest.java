package io.papermc.paper.world;

import java.lang.reflect.Method;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;
import org.bukkit.support.RegistryHelper;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AllFeatures
public class NoiseFillTest {
    private boolean optimizedFirst;
    private long baselineNanos;
    private long optimizedNanos;

    /** Local benchmark: real density sampling and writes, with output equivalence checked each round. */
    public static void main(String[] args) throws Exception {
        RegistryHelper.setup(net.minecraft.world.flag.FeatureFlags.REGISTRY.allFlags());
        NoiseFillTest comparison = new NoiseFillTest();
        long[] baseline = new long[9];
        long[] optimized = new long[9];
        for (int round = -4; round < baseline.length; round++) {
            comparison.optimizedFirst = (round & 1) == 0;
            comparison.matchesOriginalTerrainHeightmapsAndFluidUpdates();
            if (round >= 0) {
                baseline[round] = comparison.baselineNanos;
                optimized[round] = comparison.optimizedNanos;
            }
        }
        java.util.Arrays.sort(baseline);
        java.util.Arrays.sort(optimized);
        System.out.printf(java.util.Locale.ROOT,
            "Noise fill, 18 chunks, 4 warmup + 9 measured rounds: baseline median %.2f ms, optimized median %.2f ms, ratio %.3f%n",
            baseline[4] / 1e6, optimized[4] / 1e6, optimized[4] / (double) baseline[4]);
    }

    @Test
    void matchesOriginalTerrainHeightmapsAndFluidUpdates() throws Exception {
        assertFalse(SharedConstants.DEBUG_AQUIFERS);
        var registries = RegistryHelper.registryAccess();
        var factory = PalettedContainerFactory.create(registries);
        Method fill = NoiseBasedChunkGenerator.class.getDeclaredMethod("doFill", NoiseChunk.class, ChunkAccess.class);
        fill.setAccessible(true);
        Method picker = NoiseBasedChunkGenerator.class.getDeclaredMethod("createFluidPicker", NoiseGeneratorSettings.class);
        picker.setAccessible(true);
        this.baselineNanos = 0;
        this.optimizedNanos = 0;
        for (var key : java.util.List.of(NoiseGeneratorSettings.OVERWORLD, NoiseGeneratorSettings.NETHER, NoiseGeneratorSettings.END)) {
            var holder = registries.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(key);
            var settings = holder.value();
            var generator = new NoiseBasedChunkGenerator(new FixedBiomeSource(factory.defaultBiome()), holder);
            var height = LevelHeightAccessor.create(settings.noiseSettings().minY(), settings.noiseSettings().height());
            for (long seed : new long[]{0, -123456789L}) {
                var random = RandomState.create(registries.lookupOrThrow(Registries.NOISE), seed, settings);
                for (ChunkPos pos : new ChunkPos[]{new ChunkPos(0, 0), new ChunkPos(-17, 29), new ChunkPos(1875, -1875)}) {
                    var expected = new ProtoChunk(pos, UpgradeData.EMPTY, height, factory, null);
                    var actual = new ProtoChunk(pos, UpgradeData.EMPTY, height, factory, null);
                    // Include pre-existing terrain/maps: early exits must retain update/rescan semantics.
                    if (pos.x() == -17) {
                        for (ProtoChunk chunk : new ProtoChunk[]{expected, actual}) {
                            var block = new BlockPos(pos.getMinBlockX(), height.getMinY() + 20, pos.getMinBlockZ());
                            chunk.setBlockState(block, Blocks.STONE.defaultBlockState(), 0);
                            for (Heightmap.Types type : new Heightmap.Types[]{Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG}) {
                                chunk.getOrCreateHeightmapUnprimed(type).update(0, block.getY(), 0, Blocks.STONE.defaultBlockState());
                            }
                        }
                    }
                    var volume = new DensityVolume(16, height.getHeight(), 16, pos.getMinBlockX(), height.getMinY(), pos.getMinBlockZ());
                    var fluids = (Aquifer.FluidPicker) picker.invoke(null, settings);
                    for (int phase = 0; phase < 2; phase++) {
                        boolean optimized = (phase == 0) == this.optimizedFirst;
                        try (var noise = new NoiseChunk(random, null, settings, fluids, Blender.empty(), volume)) {
                            long start = System.nanoTime();
                            if (optimized) {
                                fill.invoke(generator, noise, actual);
                                this.optimizedNanos += System.nanoTime() - start;
                            } else {
                                reference(noise, expected, settings);
                                this.baselineNanos += System.nanoTime() - start;
                            }
                        }
                    }
                    for (int section = 0; section < actual.getSections().length; section++) {
                        var left = expected.getSection(section);
                        var right = actual.getSection(section);
                        for (int y = 0; y < 16; y++) {
                            for (int z = 0; z < 16; z++) {
                                for (int x = 0; x < 16; x++) {
                                    assertSame(left.getBlockState(x, y, z), right.getBlockState(x, y, z));
                                }
                            }
                        }
                        assertEquals(left.hasOnlyAir(), right.hasOnlyAir());
                        assertEquals(left.hasFluid(), right.hasFluid());
                        assertEquals(left.isRandomlyTicking(), right.isRandomlyTicking());
                    }
                    for (Heightmap.Types type : new Heightmap.Types[]{Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG}) {
                        assertArrayEquals(expected.getOrCreateHeightmapUnprimed(type).getRawData(), actual.getOrCreateHeightmapUnprimed(type).getRawData());
                    }
                    assertArrayEquals(expected.getPostProcessing(), actual.getPostProcessing());
                }
            }
        }
    }

    private static void reference(final NoiseChunk noiseChunk, final ChunkAccess chunk, final NoiseGeneratorSettings settings) {
        final BlockState AIR = Blocks.AIR.defaultBlockState();
        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap worldSurface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        Aquifer aquifer = noiseChunk.aquifer();
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        DensityVolume volume = noiseChunk.volume();
        DensitySampler.Bound finalDensity = noiseChunk.cachingSamplers().get(settings.noiseRouter().finalDensity());

        try (ScopedDensityBuffer densityBuffer = finalDensity.sampleVolume(volume)) {
            for (int z = 0; z < volume.sizeZ(); z++) {
                int blockZ = volume.blockZ(z);

                for (int x = 0; x < volume.sizeX(); x++) {
                    int blockX = volume.blockX(x);

                    for (int y = volume.sizeY() - 1; y >= 0; y--) {
                        int blockY = volume.blockY(y);
                        LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(blockY));
                        float density = densityBuffer.get(volume.indexUnchecked(x, y, z));
                        BlockState state = aquifer.computeSubstance(blockX, blockY, blockZ, density);
                        if (state == null) {
                            state = settings.defaultBlock();
                        }

                        // DEBUG_AQUIFERS is asserted false by this test.
                        if (state != AIR) {
                            section.setBlockState(x, SectionPos.sectionRelative(blockY), z, state, false);
                            oceanFloor.update(x, blockY, z, state);
                            worldSurface.update(x, blockY, z, state);
                            if (aquifer.shouldScheduleFluidUpdate() && !state.getFluidState().isEmpty()) {
                                blockPos.set(blockX, blockY, blockZ);
                                chunk.markPosForPostProcessing(blockPos);
                            }
                        }
                    }
                }
            }
        }
    }

}
