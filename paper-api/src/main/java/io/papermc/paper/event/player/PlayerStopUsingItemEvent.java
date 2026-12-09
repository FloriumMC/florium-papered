package io.papermc.paper.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

/**
 * Called when the server detects a player stopping using an item.
 * Examples of this are letting go of the interact button when holding a bow, an edible item, or a spyglass.
 */
@NullMarked
public class PlayerStopUsingItemEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private ItemStack item;
    private int ticksHeldFor;

    public PlayerStopUsingItemEvent(final Player player, final ItemStack item, final int ticksHeldFor) {
        super(player);
        this.item = item;
        this.ticksHeldFor = ticksHeldFor;
    }

    /**
     * Gets the exact item the player is releasing
     *
     * @return ItemStack the exact item the player released
     */
    public ItemStack getItem() {
        return this.item;
    }

    /**
     * Gets the number of ticks the item was held for
     *
     * @return int the number of ticks the item was held for
     */
    public int getTicksHeldFor() {
        return this.ticksHeldFor;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerStopUsingItemEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerStopUsingItemEvent(final Player player, final ItemStack item, final int ticksHeldFor) {
        this.item = null;
        this.ticksHeldFor = 0;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.item = item;
        this.ticksHeldFor = ticksHeldFor;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerStopUsingItemEvent build(final Player player, final ItemStack item, final int ticksHeldFor) {
        PlayerStopUsingItemEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerStopUsingItemEvent(player, item, ticksHeldFor);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerStopUsingItemEvent(player, item, ticksHeldFor);
        }
        return floriumEvent;
    }
}
