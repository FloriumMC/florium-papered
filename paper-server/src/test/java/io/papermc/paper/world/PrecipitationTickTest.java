package io.papermc.paper.world;

import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.mockito.Mockito.*;

@Normal
class PrecipitationTickTest {
    private static final BlockPos TOP = new BlockPos(-17, 64, 15);
    private static final BlockPos BELOW = TOP.below();

    static Stream<BlockState> nonFreezableStates() {
        return Stream.of(Blocks.STONE.defaultBlockState(), Blocks.AIR.defaultBlockState(),
            Blocks.LAVA.defaultBlockState(), Blocks.ICE.defaultBlockState(),
            Blocks.OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
    }

    private ServerLevel level(boolean raining) {
        ServerLevel level = mock(ServerLevel.class);
        doCallRealMethod().when(level).tickPrecipitation(TOP);
        when(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, TOP)).thenReturn(TOP);
        when(level.isInsideBuildHeight(BELOW.getY())).thenReturn(true);
        when(level.isRaining()).thenReturn(raining);
        return level;
    }

    @ParameterizedTest
    @MethodSource("nonFreezableStates")
    void dryNonWaterSkipsBiomeLookup(BlockState state) {
        ServerLevel level = level(false);
        when(level.getBlockState(BELOW)).thenReturn(state);
        level.tickPrecipitation(TOP);
        verify(level, never()).getBiome(TOP);
    }

    @Test
    void dryWaterStillChecksFreezing() {
        ServerLevel level = level(false);
        when(level.getBlockState(BELOW)).thenReturn(Blocks.WATER.defaultBlockState());
        Biome biome = mock(Biome.class);
        when(level.getBiome(TOP)).thenReturn(Holder.direct(biome));
        level.tickPrecipitation(TOP);
        verify(biome).shouldFreeze(level, BELOW);
    }

    @Test
    void dryOutsideBuildHeightSkipsLookup() {
        ServerLevel level = level(false);
        when(level.isInsideBuildHeight(BELOW.getY())).thenReturn(false);
        level.tickPrecipitation(TOP);
        verify(level, never()).getBlockState(BELOW);
        verify(level, never()).getBiome(TOP);
    }

    @Test
    void rainStillEvaluatesSnowAndPrecipitation() {
        ServerLevel level = level(true);
        Biome biome = mock(Biome.class);
        when(level.getBiome(TOP)).thenReturn(Holder.direct(biome));
        GameRules rules = mock(GameRules.class);
        when(level.getGameRules()).thenReturn(rules);
        when(rules.get(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT)).thenReturn(8);
        when(biome.getPrecipitationAt(BELOW, 0)).thenReturn(Biome.Precipitation.NONE);
        level.tickPrecipitation(TOP);
        verify(biome).shouldFreeze(level, BELOW);
        verify(biome).shouldSnow(level, TOP);
        verify(biome).getPrecipitationAt(BELOW, 0);
    }
}
