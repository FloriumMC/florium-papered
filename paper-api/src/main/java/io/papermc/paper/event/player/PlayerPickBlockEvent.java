package io.papermc.paper.event.player;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Event that is fired when a player uses the pick item functionality on a block
 * (middle-clicking a block to get the appropriate item).
 * After the handling of this event, the contents of the source and the target slot will be swapped,
 * and the currently selected hotbar slot of the player will be set to the target slot.
 */
@NullMarked
public class PlayerPickBlockEvent extends PlayerPickItemEvent {

    private Block block;

    @ApiStatus.Internal
    public PlayerPickBlockEvent(final Player player, final Block block, final ItemStack item, final boolean includeData, final int targetSlot, final int sourceSlot) {
        super(player, item, includeData, targetSlot, sourceSlot);
        this.block = block;
    }

    /**
     * Retrieves the block associated with this event.
     *
     * @return the block involved in the event
     */
    public Block getBlock() {
        return this.block;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerPickBlockEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerPickBlockEvent(final Player player, final Block block, final ItemStack item, final boolean includeData, final int targetSlot, final int sourceSlot) {
        this.block = null;
        super.floriumInit_io_papermc_paper_event_player_PlayerPickItemEvent(player, item, includeData, targetSlot, sourceSlot);
        this.block = block;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerPickBlockEvent build(final Player player, final Block block, final ItemStack item, final boolean includeData, final int targetSlot, final int sourceSlot) {
        PlayerPickBlockEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerPickBlockEvent(player, block, item, includeData, targetSlot, sourceSlot);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerPickBlockEvent(player, block, item, includeData, targetSlot, sourceSlot);
        }
        return floriumEvent;
    }
}
