package io.papermc.paper.event.player;

import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.MerchantRecipe;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when a player trades with a villager or wandering trader
 */
@NullMarked
public class PlayerTradeEvent extends PlayerPurchaseEvent {

    @ApiStatus.Internal
    public PlayerTradeEvent(final Player player, final AbstractVillager villager, final MerchantRecipe trade, final boolean rewardExp, final boolean increaseTradeUses) {
        super(player, villager, trade, rewardExp, increaseTradeUses);
    }

    @Override
    public AbstractVillager getMerchant() {
        return (AbstractVillager) super.getMerchant();
    }

    /**
     * Gets the Villager or Wandering trader associated with this event
     *
     * @return the villager or wandering trader
     * @see #getMerchant()
     */
    @ApiStatus.Obsolete
    public AbstractVillager getVillager() {
        return getMerchant();
    }


    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerTradeEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerTradeEvent(final Player player, final AbstractVillager villager, final MerchantRecipe trade, final boolean rewardExp, final boolean increaseTradeUses) {
        super.floriumInit_io_papermc_paper_event_player_PlayerPurchaseEvent(player, villager, trade, rewardExp, increaseTradeUses);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerTradeEvent build(final Player player, final AbstractVillager villager, final MerchantRecipe trade, final boolean rewardExp, final boolean increaseTradeUses) {
        PlayerTradeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerTradeEvent(player, villager, trade, rewardExp, increaseTradeUses);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerTradeEvent(player, villager, trade, rewardExp, increaseTradeUses);
        }
        return floriumEvent;
    }
}
