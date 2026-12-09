package io.papermc.paper.event.player;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when a player places an item in or takes an item out of a flowerpot.
 */
@NullMarked
public class PlayerFlowerPotManipulateEvent extends PlayerEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Block flowerpot;
    private ItemStack item;
    private boolean placing;

    private boolean cancelled;

    @ApiStatus.Internal
    public PlayerFlowerPotManipulateEvent(final Player player, final Block flowerpot, final ItemStack item, final boolean placing) {
        super(player);
        this.flowerpot = flowerpot;
        this.item = item;
        this.placing = placing;
    }

    /**
     * Gets the flowerpot that is involved in this event.
     *
     * @return the flowerpot that is involved with this event
     */
    public Block getFlowerpot() {
        return this.flowerpot;
    }

    /**
     * Gets the item being placed, or taken from, the flower pot.
     * Check if placing with {@link #isPlacing()}.
     *
     * @return the item placed, or taken from, the flowerpot
     */
    public ItemStack getItem() {
        return this.item;
    }

    /**
     * Gets if the item is being placed into the flowerpot.
     *
     * @return if the item is being placed into the flowerpot
     */
    public boolean isPlacing() {
        return this.placing;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerFlowerPotManipulateEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerFlowerPotManipulateEvent(final Player player, final Block flowerpot, final ItemStack item, final boolean placing) {
        this.flowerpot = null;
        this.item = null;
        this.placing = false;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.flowerpot = flowerpot;
        this.item = item;
        this.placing = placing;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerFlowerPotManipulateEvent build(final Player player, final Block flowerpot, final ItemStack item, final boolean placing) {
        PlayerFlowerPotManipulateEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerFlowerPotManipulateEvent(player, flowerpot, item, placing);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerFlowerPotManipulateEvent(player, flowerpot, item, placing);
        }
        return floriumEvent;
    }
}
