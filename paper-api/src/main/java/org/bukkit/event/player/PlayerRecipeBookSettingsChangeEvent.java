package org.bukkit.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player changes recipe book settings.
 */
public class PlayerRecipeBookSettingsChangeEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private RecipeBookType recipeBookType;
    private boolean open;
    private boolean filtering;

    @ApiStatus.Internal
    public PlayerRecipeBookSettingsChangeEvent(@NotNull final Player player, @NotNull final RecipeBookType recipeBookType, final boolean open, final boolean filtering) {
        super(player);
        this.recipeBookType = recipeBookType;
        this.open = open;
        this.filtering = filtering;
    }

    /**
     * Gets the type of recipe book the player is changing the settings for.
     *
     * @return the type of recipe book
     */
    @NotNull
    public RecipeBookType getRecipeBookType() {
        return this.recipeBookType;
    }

    /**
     * Checks if the recipe book is being opened or closed.
     *
     * @return {@code true} if opening
     */
    public boolean isOpen() {
        return this.open;
    }

    /**
     * Checks if the recipe book filter is being enabled or disabled.
     *
     * @return {@code true} if enabling
     */
    public boolean isFiltering() {
        return this.filtering;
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

    /**
     * Enum representing the various types of recipe book.
     * <br>
     * Different types of recipe book are shown in different GUIs.
     */
    public enum RecipeBookType {

        /**
         * Recipe book seen in crafting table and player inventory.
         */
        CRAFTING,
        /**
         * Recipe book seen in furnace.
         */
        FURNACE,
        /**
         * Recipe book seen in blast furnace.
         */
        BLAST_FURNACE,
        /**
         * Recipe book seen in smoker.
         */
        SMOKER;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerRecipeBookSettingsChangeEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerRecipeBookSettingsChangeEvent(@NotNull final Player player, @NotNull final RecipeBookType recipeBookType, final boolean open, final boolean filtering) {
        this.recipeBookType = null;
        this.open = false;
        this.filtering = false;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.recipeBookType = recipeBookType;
        this.open = open;
        this.filtering = filtering;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerRecipeBookSettingsChangeEvent build(@NotNull final Player player, @NotNull final RecipeBookType recipeBookType, final boolean open, final boolean filtering) {
        PlayerRecipeBookSettingsChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerRecipeBookSettingsChangeEvent(player, recipeBookType, open, filtering);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerRecipeBookSettingsChangeEvent(player, recipeBookType, open, filtering);
        }
        return floriumEvent;
    }
}
