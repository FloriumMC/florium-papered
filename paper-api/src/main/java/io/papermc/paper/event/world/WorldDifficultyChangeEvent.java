package io.papermc.paper.event.world;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Difficulty;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.bukkit.event.world.WorldEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Called when a world's difficulty is changed, either by command or by api.
 * <p>
 * If the world is in {@link World#isHardcore() hardcore}
 * the resulting difficulty will always be {@link Difficulty#HARD}
 */
@NullMarked
public class WorldDifficultyChangeEvent extends WorldEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private @Nullable CommandSourceStack commandSource;
    private Difficulty difficulty;

    @ApiStatus.Internal
    public WorldDifficultyChangeEvent(final World world, final @Nullable CommandSourceStack commandSource, final Difficulty difficulty) {
        super(world);
        this.commandSource = commandSource;
        this.difficulty = difficulty;
    }

    /**
     * Gets the command source associated with this event.
     *
     * @return {@code null} if the difficulty was changed via api, otherwise the {@link CommandSourceStack}.
     */
    public @Nullable CommandSourceStack getCommandSource() {
        return this.commandSource;
    }

    /**
     * Gets the new difficulty of the world.
     *
     * @return the new difficulty.
     */
    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<WorldDifficultyChangeEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_world_WorldDifficultyChangeEvent(final World world, @Nullable final CommandSourceStack commandSource, final Difficulty difficulty) {
        this.commandSource = null;
        this.difficulty = null;
        super.floriumInit_org_bukkit_event_world_WorldEvent(world);
        this.commandSource = commandSource;
        this.difficulty = difficulty;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static WorldDifficultyChangeEvent build(final World world, @Nullable final CommandSourceStack commandSource, final Difficulty difficulty) {
        WorldDifficultyChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new WorldDifficultyChangeEvent(world, commandSource, difficulty);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_world_WorldDifficultyChangeEvent(world, commandSource, difficulty);
        }
        return floriumEvent;
    }
}
