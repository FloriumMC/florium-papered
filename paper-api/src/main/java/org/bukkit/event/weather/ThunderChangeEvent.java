package org.bukkit.event.weather;

import org.bukkit.World;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Stores data for thunder state changing in a world
 */
public class ThunderChangeEvent extends WeatherEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private boolean newThunderState;
    private Cause cause;

    private boolean cancelled;

    @ApiStatus.Internal
    public ThunderChangeEvent(@NotNull final World world, final boolean newThunderState, @NotNull final Cause cause) {
        super(world);
        this.newThunderState = newThunderState;
        this.cause = cause;
    }

    @ApiStatus.Internal
    public ThunderChangeEvent(@NotNull final World world, final boolean newThunderState) {
        this(world, newThunderState, Cause.UNKNOWN);
    }

    /**
     * Gets the state of thunder that the world is being set to
     *
     * @return {@code true} if the weather is being set to thundering, {@code false} otherwise
     */
    public boolean toThunderState() {
        return this.newThunderState;
    }

    /**
     * Gets the cause of the weather change.
     *
     * @return the weather change cause
     */
    @NotNull
    public Cause getCause() {
        return this.cause;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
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

    public enum Cause {
        COMMAND,
        NATURAL,
        SLEEP,
        PLUGIN,
        UNKNOWN
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<ThunderChangeEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_weather_ThunderChangeEvent(@NotNull final World world, final boolean newThunderState, @NotNull final Cause cause) {
        this.newThunderState = false;
        this.cause = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_weather_WeatherEvent(world);
        this.newThunderState = newThunderState;
        this.cause = cause;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ThunderChangeEvent build(@NotNull final World world, final boolean newThunderState, @NotNull final Cause cause) {
        ThunderChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ThunderChangeEvent(world, newThunderState, cause);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_weather_ThunderChangeEvent(world, newThunderState, cause);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_weather_ThunderChangeEvent(@NotNull final World world, final boolean newThunderState) {
        this.newThunderState = false;
        this.cause = null;
        this.cancelled = false;
        this.floriumInit_org_bukkit_event_weather_ThunderChangeEvent(world, newThunderState, Cause.UNKNOWN);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static ThunderChangeEvent build(@NotNull final World world, final boolean newThunderState) {
        ThunderChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new ThunderChangeEvent(world, newThunderState);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_weather_ThunderChangeEvent(world, newThunderState);
        }
        return floriumEvent;
    }
}
