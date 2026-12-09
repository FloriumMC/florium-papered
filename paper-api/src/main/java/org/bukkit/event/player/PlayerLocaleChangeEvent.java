package org.bukkit.event.player;

import net.kyori.adventure.translation.Translator;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import java.util.Locale;
import java.util.Objects;

/**
 * Called when a player changes their locale in the client settings.
 */
public class PlayerLocaleChangeEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private String locale;
    private Locale adventure$locale;

    @ApiStatus.Internal
    public PlayerLocaleChangeEvent(@NotNull Player player, @NotNull String locale) {
        super(player);
        this.locale = locale;
        this.adventure$locale = Objects.requireNonNullElse(Translator.parseLocale(locale), Locale.US);
    }

    /**
     * @return the player's new locale
     * @see Player#getLocale()
     * @apiNote in favour of {@link #locale()}
     */
    @NotNull
    public String getLocale() {
        return this.locale;
    }

    /**
     * @see Player#locale()
     * @return the player's new locale
     */
    public @NotNull Locale locale() {
        return this.adventure$locale;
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
    private static final dev.florium.events.EventInstance<PlayerLocaleChangeEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_PlayerLocaleChangeEvent(@NotNull Player player, @NotNull String locale) {
        this.locale = null;
        this.adventure$locale = null;
        super.floriumInit_org_bukkit_event_player_PlayerEvent(player);
        this.locale = locale;
        this.adventure$locale = Objects.requireNonNullElse(Translator.parseLocale(locale), Locale.US);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerLocaleChangeEvent build(@NotNull Player player, @NotNull String locale) {
        PlayerLocaleChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerLocaleChangeEvent(player, locale);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_PlayerLocaleChangeEvent(player, locale);
        }
        return floriumEvent;
    }
}
