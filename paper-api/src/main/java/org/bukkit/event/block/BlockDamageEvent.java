package org.bukkit.event.block;

import com.google.common.base.Preconditions;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a block is damaged by a player.
 * <p>
 * If this event is cancelled, the block will not be damaged.
 *
 * @see BlockDamageAbortEvent
 */
public class BlockDamageEvent extends BlockEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private BlockFace blockFace;
    private ItemStack itemInHand;
    private Player player;
    private boolean instaBreak;

    private boolean cancelled;

    @ApiStatus.Internal
    public BlockDamageEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final ItemStack itemInHand, final boolean instaBreak) {
        this(player, block, null, itemInHand, instaBreak);
    }

    @ApiStatus.Internal
    public BlockDamageEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final BlockFace blockFace, @NotNull final ItemStack itemInHand, final boolean instaBreak) { // Paper - Expose BlockFace
        super(block);
        this.instaBreak = instaBreak;
        this.blockFace = blockFace;
        this.itemInHand = itemInHand;
        this.player = player;
    }

    /**
     * Gets the player damaging the block involved in this event.
     *
     * @return The player damaging the block involved in this event
     */
    @NotNull
    public Player getPlayer() {
        return this.player;
    }

    /**
     * Gets if the block is set to instantly break when damaged by the player.
     *
     * @return {@code true} if the block should instantly break when damaged by the
     *     player
     */
    public boolean getInstaBreak() {
        return this.instaBreak;
    }

    /**
     * Sets if the block should instantly break when damaged by the player.
     *
     * @param instaBreak {@code true} if you want the block to instantly break when damaged
     *     by the player
     */
    public void setInstaBreak(boolean instaBreak) {
        this.instaBreak = instaBreak;
    }

    /**
     * Gets the ItemStack for the item currently in the player's hand.
     *
     * @return The ItemStack for the item currently in the player's hand
     */
    @NotNull
    public ItemStack getItemInHand() {
        return this.itemInHand;
    }

    /**
     * Gets the BlockFace the player is interacting with.
     *
     * @return The BlockFace clicked to damage the block
     */
    @NotNull
    public org.bukkit.block.BlockFace getBlockFace() {
        Preconditions.checkState(this.blockFace != null, "BlockFace is not available for this event, most likely due to a bad constructor call by a plugin");
        return this.blockFace;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<BlockDamageEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_block_BlockDamageEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final ItemStack itemInHand, final boolean instaBreak) {
        this.blockFace = null;
        this.itemInHand = null;
        this.player = null;
        this.instaBreak = false;
        this.cancelled = false;
        this.floriumInit_org_bukkit_event_block_BlockDamageEvent(player, block, null, itemInHand, instaBreak);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static BlockDamageEvent build(@NotNull final Player player, @NotNull final Block block, @NotNull final ItemStack itemInHand, final boolean instaBreak) {
        BlockDamageEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new BlockDamageEvent(player, block, itemInHand, instaBreak);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_block_BlockDamageEvent(player, block, itemInHand, instaBreak);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_block_BlockDamageEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final BlockFace blockFace, @NotNull final ItemStack itemInHand, final boolean instaBreak) {
        this.blockFace = null;
        this.itemInHand = null;
        this.player = null;
        this.instaBreak = false;
        this.cancelled = false;
        // Paper - Expose BlockFace
        super.floriumInit_org_bukkit_event_block_BlockEvent(block);
        this.instaBreak = instaBreak;
        this.blockFace = blockFace;
        this.itemInHand = itemInHand;
        this.player = player;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static BlockDamageEvent build(@NotNull final Player player, @NotNull final Block block, @NotNull final BlockFace blockFace, @NotNull final ItemStack itemInHand, final boolean instaBreak) {
        BlockDamageEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new BlockDamageEvent(player, block, blockFace, itemInHand, instaBreak);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_block_BlockDamageEvent(player, block, blockFace, itemInHand, instaBreak);
        }
        return floriumEvent;
    }
}
