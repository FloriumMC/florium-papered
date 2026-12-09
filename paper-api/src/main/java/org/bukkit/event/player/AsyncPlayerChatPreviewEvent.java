package org.bukkit.event.player;

import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Used to format chat for chat preview. If this event is used, then the result
 * of the corresponding {@link AsyncPlayerChatEvent} <b>must</b> be formatted in
 * the same way.
 *
 * @apiNote chat previews have been removed
 */
public class AsyncPlayerChatPreviewEvent extends AsyncPlayerChatEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    @ApiStatus.Internal
    public AsyncPlayerChatPreviewEvent(final boolean async, @NotNull final Player player, @NotNull final String message, @NotNull final Set<Player> players) {
        super(async, player, message, players);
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
    private static final dev.florium.events.EventInstance<AsyncPlayerChatPreviewEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_player_AsyncPlayerChatPreviewEvent(final boolean async, @NotNull final Player player, @NotNull final String message, @NotNull final Set<Player> players) {
        super.floriumInit_org_bukkit_event_player_AsyncPlayerChatEvent(async, player, message, players);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static AsyncPlayerChatPreviewEvent build(final boolean async, @NotNull final Player player, @NotNull final String message, @NotNull final Set<Player> players) {
        AsyncPlayerChatPreviewEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new AsyncPlayerChatPreviewEvent(async, player, message, players);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_player_AsyncPlayerChatPreviewEvent(async, player, message, players);
        }
        return floriumEvent;
    }
}
