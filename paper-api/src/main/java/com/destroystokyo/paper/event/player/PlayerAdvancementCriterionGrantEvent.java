package com.destroystokyo.paper.event.player;

import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called after a player is granted a criteria in an advancement.
 * If cancelled the criteria will be revoked.
 */
@NullMarked
public class PlayerAdvancementCriterionGrantEvent extends PlayerEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Advancement advancement;
    private String criterion;
    private AdvancementProgress advancementProgress;

    private boolean cancelled;

    @ApiStatus.Internal
    public PlayerAdvancementCriterionGrantEvent(final Player player, final Advancement advancement, final String criterion) {
        super(player);
        this.advancement = advancement;
        this.criterion = criterion;
        this.advancementProgress = player.getAdvancementProgress(advancement);
    }

    /**
     * Get the advancement which has been affected.
     *
     * @return affected advancement
     */
    public Advancement getAdvancement() {
        return this.advancement;
    }

    /**
     * Get the criterion which has been granted.
     *
     * @return granted criterion
     */
    public String getCriterion() {
        return this.criterion;
    }

    /**
     * Gets the current AdvancementProgress.
     *
     * @return advancement progress
     */
    public AdvancementProgress getAdvancementProgress() {
        return this.advancementProgress;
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
    private static final dev.florium.events.EventInstance<PlayerAdvancementCriterionGrantEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_com_destroystokyo_paper_event_player_PlayerAdvancementCriterionGrantEvent(final Player player, final Advancement advancement, final String criterion) {
        this.advancement = null;
        this.criterion = null;
        this.advancementProgress = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.advancement = advancement;
        this.criterion = criterion;
        this.advancementProgress = player.getAdvancementProgress(advancement);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerAdvancementCriterionGrantEvent build(final Player player, final Advancement advancement, final String criterion) {
        PlayerAdvancementCriterionGrantEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerAdvancementCriterionGrantEvent(player, advancement, criterion);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_com_destroystokyo_paper_event_player_PlayerAdvancementCriterionGrantEvent(player, advancement, criterion);
        }
        return floriumEvent;
    }
}
