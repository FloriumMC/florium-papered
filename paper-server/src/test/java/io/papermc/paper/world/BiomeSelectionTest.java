package io.papermc.paper.world;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.BiomeManager;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Normal
class BiomeSelectionTest {
    @Test
    void matchesVanillaForEveryFractionAndExtremeCoordinates() {
        Random random = new Random(0xB10AE);
        int[] selected = new int[3];
        for (int iteration = 0; iteration < 512; iteration++) {
            long seed = random.nextLong();
            BiomeManager manager = manager(seed, selected);
            int baseX = random.nextInt();
            int baseY = random.nextInt();
            int baseZ = random.nextInt();
            for (int offset = 0; offset < 64; offset++) {
                verify(manager, selected, seed, baseX + (offset & 3), baseY + ((offset >> 2) & 3), baseZ + (offset >> 4));
            }
        }
        for (long seed : new long[]{0, -1, Long.MIN_VALUE, Long.MAX_VALUE}) {
            BiomeManager manager = manager(seed, selected);
            for (int x : new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE, -30_000_000, -2, -1, 0, 1, 2, 30_000_000}) {
                for (int y = -64; y <= 320; y++) {
                    verify(manager, selected, seed, x, y, -x);
                }
            }
        }
    }

    private static BiomeManager manager(long seed, int[] selected) {
        return new BiomeManager((x, y, z) -> {
            selected[0] = x;
            selected[1] = y;
            selected[2] = z;
            return null; // Only the chosen coordinates are under test; no registries are needed.
        }, seed);
    }

    private static void verify(BiomeManager manager, int[] selected, long seed, int x, int y, int z) {
        BlockPos expected = vanilla(seed, x, y, z);
        manager.getBiome(x, y, z);
        assertEquals(expected.getX(), selected[0]);
        assertEquals(expected.getY(), selected[1]);
        assertEquals(expected.getZ(), selected[2]);
        manager.getBiome(new BlockPos(x, y, z));
        assertEquals(expected, new BlockPos(selected[0], selected[1], selected[2]));
    }

    // Unpruned vanilla corner search, with the original order and strict tie comparison.
    static BlockPos vanilla(long seed, int x, int y, int z) {
        int absX = x - 2;
        int absY = y - 2;
        int absZ = z - 2;
        int parentX = absX >> 2;
        int parentY = absY >> 2;
        int parentZ = absZ >> 2;
        double fractX = (absX & 3) / 4.0;
        double fractY = (absY & 3) / 4.0;
        double fractZ = (absZ & 3) / 4.0;
        int winner = 0;
        double nearest = Double.POSITIVE_INFINITY;
        for (int i = 0; i < 8; i++) {
            int cornerX = parentX + ((i >> 2) & 1);
            int cornerY = parentY + ((i >> 1) & 1);
            int cornerZ = parentZ + (i & 1);
            long mixed = seed;
            for (int coordinate : new int[]{cornerX, cornerY, cornerZ, cornerX, cornerY, cornerZ}) {
                mixed = mixed * (mixed * 6364136223846793005L + 1442695040888963407L) + coordinate;
            }
            double dx = fractX - ((i >> 2) & 1) + fiddle(mixed);
            mixed = mixed * (mixed * 6364136223846793005L + 1442695040888963407L) + seed;
            double dy = fractY - ((i >> 1) & 1) + fiddle(mixed);
            mixed = mixed * (mixed * 6364136223846793005L + 1442695040888963407L) + seed;
            double dz = fractZ - (i & 1) + fiddle(mixed);
            double distance = dz * dz + dy * dy + dx * dx;
            if (nearest > distance) {
                winner = i;
                nearest = distance;
            }
        }
        return new BlockPos(parentX + ((winner >> 2) & 1), parentY + ((winner >> 1) & 1), parentZ + (winner & 1));
    }

    private static double fiddle(long seed) {
        return (double) (((seed >> 24) & 1023) - 512) * (0.9 / 1024.0);
    }
}
