package io.papermc.paper.event.entity;

import org.bukkit.entity.FishHook;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Called just before a {@link FishHook}'s {@link FishHook.HookState} is changed.
 *
 * <p>If you want to monitor a player's fishing state transition, you can use {@link PlayerFishEvent}.</p>
 */
@NullMarked
public final class FishHookStateChangeEvent extends EntityEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private FishHook.HookState newHookState;

    @ApiStatus.Internal
    public FishHookStateChangeEvent(final FishHook entity, final FishHook.HookState newHookState) {
        super(entity);
        this.newHookState = newHookState;
    }

    /**
     * Get the <strong>new</strong> hook state of the {@link FishHook}.
     *
     * <p>Refer to {@link FishHook#getState()} to get the current hook state.</p>
     *
     * @return the <strong>new</strong> hook state
     */
    public FishHook.HookState getNewHookState() {
        return this.newHookState;
    }

    @Override
    public FishHook getEntity() {
        return (FishHook) super.getEntity();
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<FishHookStateChangeEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_FishHookStateChangeEvent(final FishHook entity, final FishHook.HookState newHookState) {
        this.newHookState = null;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(entity);
        this.newHookState = newHookState;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static FishHookStateChangeEvent build(final FishHook entity, final FishHook.HookState newHookState) {
        FishHookStateChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new FishHookStateChangeEvent(entity, newHookState);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_FishHookStateChangeEvent(entity, newHookState);
        }
        return floriumEvent;
    }
}
