package org.bukkit.event.player;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called when a player discovers a new recipe in the recipe book.
 */
@NullMarked
public class PlayerRecipeDiscoverEvent extends PlayerEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private NamespacedKey recipe;
    private boolean cancelled;
    private boolean showNotification;

    @ApiStatus.Internal
    public PlayerRecipeDiscoverEvent(Player player, NamespacedKey recipe, boolean showNotification) {
        super(player);
        this.recipe = recipe;
        this.showNotification = showNotification;
    }

    /**
     * Get the namespaced key of the discovered recipe.
     *
     * @return the discovered recipe
     */
    public NamespacedKey getRecipe() {
        return this.recipe;
    }

    /**
     * Get if the player should be notified (toast) of the discovery.
     *
     * @return true if the player should be notified
     */
    public boolean shouldShowNotification() {
        return this.showNotification;
    }

    /**
     * Set if the player should be notified (toast) of the discovery.
     *
     * @param showNotification true if the player should be notified
     */
    public void shouldShowNotification(boolean showNotification) {
        this.showNotification = showNotification;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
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
    private static final dev.florium.events.EventInstance<PlayerRecipeDiscoverEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerRecipeDiscoverEvent(Player player, NamespacedKey recipe, boolean showNotification) {
        this.recipe = null;
        this.cancelled = false;
        this.showNotification = false;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.recipe = recipe;
        this.showNotification = showNotification;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerRecipeDiscoverEvent build(Player player, NamespacedKey recipe, boolean showNotification) {
        PlayerRecipeDiscoverEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerRecipeDiscoverEvent(player, recipe, showNotification);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerRecipeDiscoverEvent(player, recipe, showNotification);
        }
        return floriumEvent;
    }
}
