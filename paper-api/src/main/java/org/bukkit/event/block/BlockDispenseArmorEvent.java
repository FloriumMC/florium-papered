package org.bukkit.event.block;

import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when an equippable item is dispensed from a block and equipped on a
 * nearby entity.
 * <p>
 * If this event is cancelled, the equipment will not be
 * equipped on the target entity.
 */
public class BlockDispenseArmorEvent extends BlockDispenseEvent {

    private LivingEntity target;

    @ApiStatus.Internal
    public BlockDispenseArmorEvent(@NotNull Block block, @NotNull ItemStack dispensed, @NotNull LivingEntity target) {
        super(block, dispensed, new Vector(0, 0, 0));
        this.target = target;
    }

    /**
     * Get the living entity on which the armor was dispensed.
     *
     * @return the target entity
     */
    @NotNull
    public LivingEntity getTargetEntity() {
        return this.target;
    }

    private final Vector floriumZeroVelocity = new Vector();

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<BlockDispenseArmorEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_block_BlockDispenseArmorEvent(@NotNull Block block, @NotNull ItemStack dispensed, @NotNull LivingEntity target) {
        this.target = null;
        super.floriumInit_org_bukkit_event_block_BlockDispenseEvent(block, dispensed, this.floriumZeroVelocity.zero());
        this.target = target;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static BlockDispenseArmorEvent build(@NotNull Block block, @NotNull ItemStack dispensed, @NotNull LivingEntity target) {
        BlockDispenseArmorEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new BlockDispenseArmorEvent(block, dispensed, target);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_block_BlockDispenseArmorEvent(block, dispensed, target);
        }
        return floriumEvent;
    }
}
