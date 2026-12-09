package io.papermc.paper.event.entity;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.entity.PotionSplashEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Called when a splash water potion "splashes" and affects
 * different entities in different ways.
 */
@NullMarked
public class WaterBottleSplashEvent extends PotionSplashEvent {

    private Set<LivingEntity> rehydrate;
    private Set<LivingEntity> extinguish;

    @ApiStatus.Internal
    public WaterBottleSplashEvent(
        final ThrownPotion potion,
        final @Nullable Entity hitEntity,
        final @Nullable Block hitBlock,
        final @Nullable BlockFace hitFace,
        final Map<LivingEntity, Double> affectedEntities,
        final Set<LivingEntity> rehydrate,
        final Set<LivingEntity> extinguish
    ) {
        super(potion, hitEntity, hitBlock, hitFace, affectedEntities);
        this.rehydrate = rehydrate;
        this.extinguish = extinguish;
    }

    /**
     * Gets an immutable collection of entities that
     * will take damage as a result of this event. Use
     * other methods on this class to modify which entities
     * take damage.
     *
     * @return an immutable collection of entities
     * @see #doNotDamageAsWaterSensitive(LivingEntity)
     * @see #damageAsWaterSensitive(LivingEntity)
     */
    public @Unmodifiable Collection<LivingEntity> getToDamage() {
        return this.affectedEntities.entrySet().stream().filter(entry -> entry.getValue() > 0).map(Map.Entry::getKey).collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Removes this entity from the group that
     * will be damaged.
     *
     * @param entity entity to remove
     */
    public void doNotDamageAsWaterSensitive(final LivingEntity entity) {
        this.affectedEntities.remove(entity);
    }

    /**
     * Adds this entity to the group that
     * will be damaged
     *
     * @param entity entity to add
     */
    public void damageAsWaterSensitive(final LivingEntity entity) {
        this.affectedEntities.put(entity, 1.0);
    }

    /**
     * Get a mutable collection of entities
     * that will be rehydrated by this.
     * <p>
     * As of 1.19.3 this only will contain Axolotls as they
     * are the only entity type that can be rehydrated, but
     * it may change in the future.
     *
     * @return the entities
     */
    public Collection<LivingEntity> getToRehydrate() {
        return this.rehydrate;
    }

    /**
     * Get a mutable collection of entities that will
     * be extinguished as a result of this event.
     *
     * @return entities to be extinguished
     */
    public Collection<LivingEntity> getToExtinguish() {
        return this.extinguish;
    }

    /**
     * @return a confusing collection, don't use it
     * @apiNote Use {@link #getToDamage()}
     */
    @Override
    public Collection<LivingEntity> getAffectedEntities() {
        return super.getAffectedEntities();
    }

    /**
     * Doesn't make sense for this event as intensity doesn't vary.
     *
     * @return a confusing value
     * @apiNote check if {@link #getToDamage()} contains an entity
     */
    @Override
    public double getIntensity(final LivingEntity entity) {
        return super.getIntensity(entity);
    }

    /**
     * Doesn't make sense for this event as intensity doesn't vary.
     *
     * @apiNote use {@link #damageAsWaterSensitive(LivingEntity)}
     * or {@link #doNotDamageAsWaterSensitive(LivingEntity)} to change which entities are
     * damaged
     */
    @Override
    public void setIntensity(final LivingEntity entity, final double intensity) {
        super.setIntensity(entity, intensity);
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<WaterBottleSplashEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_WaterBottleSplashEvent(final ThrownPotion potion, @Nullable final Entity hitEntity, @Nullable final Block hitBlock, @Nullable final BlockFace hitFace, final Map<LivingEntity, Double> affectedEntities, final Set<LivingEntity> rehydrate, final Set<LivingEntity> extinguish) {
        this.rehydrate = null;
        this.extinguish = null;
        super.floriumInit_org_bukkit_event_entity_PotionSplashEvent(potion, hitEntity, hitBlock, hitFace, affectedEntities);
        this.rehydrate = rehydrate;
        this.extinguish = extinguish;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static WaterBottleSplashEvent build(final ThrownPotion potion, @Nullable final Entity hitEntity, @Nullable final Block hitBlock, @Nullable final BlockFace hitFace, final Map<LivingEntity, Double> affectedEntities, final Set<LivingEntity> rehydrate, final Set<LivingEntity> extinguish) {
        WaterBottleSplashEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new WaterBottleSplashEvent(potion, hitEntity, hitBlock, hitFace, affectedEntities, rehydrate, extinguish);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_WaterBottleSplashEvent(potion, hitEntity, hitBlock, hitFace, affectedEntities, rehydrate, extinguish);
        }
        return floriumEvent;
    }
}
