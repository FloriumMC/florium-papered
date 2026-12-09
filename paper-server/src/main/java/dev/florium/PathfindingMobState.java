package dev.florium;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;

public record PathfindingMobState(BlockPos position, AABB box, double x, double y, double z,
                                  float width, float height, float stepHeight, int maxFallDistance,
                                  int seaLevel, Map<PathType, Float> costs) {
    public PathfindingMobState {
        position = position.immutable();
        costs = Map.copyOf(costs);
    }

    public static PathfindingMobState capture(final Mob mob) {
        final Map<PathType, Float> costs = new EnumMap<>(PathType.class);
        for (final PathType type : PathType.values()) {
            costs.put(type, mob.getPathfindingMalus(type));
        }
        return new PathfindingMobState(mob.blockPosition(), mob.getBoundingBox(), mob.getX(), mob.getY(), mob.getZ(),
            mob.getBbWidth(), mob.getBbHeight(), mob.maxUpStep(), mob.getMaxFallDistance(), mob.level().getSeaLevel(), costs);
    }

    public float malus(final PathType type) {
        return this.costs.get(type);
    }
}
