package org.bukkit.event.weather;

import org.bukkit.World;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Stores data for weather changing in a world
 */
public class WeatherChangeEvent extends WeatherEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private boolean newWeatherState;
    private Cause cause;

    private boolean cancelled;

    @ApiStatus.Internal
    public WeatherChangeEvent(@NotNull final World world, final boolean newWeatherState, @NotNull Cause cause) {
        super(world);
        this.newWeatherState = newWeatherState;
        this.cause = cause;
    }

    @ApiStatus.Internal
    public WeatherChangeEvent(@NotNull final World world, final boolean newWeatherState) {
        this(world, newWeatherState, Cause.UNKNOWN);
    }

    /**
     * Gets the state of weather that the world is being set to
     *
     * @return {@code true} if the weather is being set to raining, {@code false} otherwise
     */
    public boolean toWeatherState() {
        return this.newWeatherState;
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
    private static final dev.florium.events.EventInstance<WeatherChangeEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_weather_WeatherChangeEvent(@NotNull final World world, final boolean newWeatherState, @NotNull Cause cause) {
        this.newWeatherState = false;
        this.cause = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_weather_WeatherEvent(world);
        this.newWeatherState = newWeatherState;
        this.cause = cause;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static WeatherChangeEvent build(@NotNull final World world, final boolean newWeatherState, @NotNull Cause cause) {
        WeatherChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new WeatherChangeEvent(world, newWeatherState, cause);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_weather_WeatherChangeEvent(world, newWeatherState, cause);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_weather_WeatherChangeEvent(@NotNull final World world, final boolean newWeatherState) {
        this.newWeatherState = false;
        this.cause = null;
        this.cancelled = false;
        this.floriumInit_org_bukkit_event_weather_WeatherChangeEvent(world, newWeatherState, Cause.UNKNOWN);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static WeatherChangeEvent build(@NotNull final World world, final boolean newWeatherState) {
        WeatherChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new WeatherChangeEvent(world, newWeatherState);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_weather_WeatherChangeEvent(world, newWeatherState);
        }
        return floriumEvent;
    }
}
