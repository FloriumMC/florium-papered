package io.papermc.paper.event.world;

import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.world.WorldEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Called when a world's gamerule is changed, either by command, world options menu, or by api.
 * @see <a href="https://minecraft.wiki/w/Game_rule#Modifying_game_rules">Modifying game rules - Minecraft wiki</a>
 */
@NullMarked
public class WorldGameRuleChangeEvent extends WorldEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private @Nullable CommandSender commandSender;
    protected GameRule<?> gameRule;
    private String value;
    private boolean cancelled;

    @ApiStatus.Internal
    public WorldGameRuleChangeEvent(final World world, final @Nullable CommandSender commandSender, final GameRule<?> gameRule, final String value) {
        super(world);
        this.commandSender = commandSender;
        this.gameRule = gameRule;
        this.value = value;
    }

    /**
     * Gets the command sender associated with this event.
     *
     * @return {@code null} if the gamerule was changed via api, otherwise the {@link CommandSender}.
     */
    public @Nullable CommandSender getCommandSender() {
        return this.commandSender;
    }

    /**
     * Gets the game rule associated with this event.
     *
     * @return the gamerule being changed.
     */
    public GameRule<?> getGameRule() {
        return this.gameRule;
    }

    /**
     * Gets the new value of the gamerule.
     *
     * @return the new value of the gamerule.
     */
    public String getValue() {
        return this.value;
    }

    /**
     * Sets the new value of this gamerule.
     *
     * @param value the new value of the gamerule.
     */
    public void setValue(final String value) {
        this.value = value;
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
    private static final dev.florium.events.EventInstance<WorldGameRuleChangeEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_world_WorldGameRuleChangeEvent(final World world, @Nullable final CommandSender commandSender, final GameRule<?> gameRule, final String value) {
        this.commandSender = null;
        this.gameRule = null;
        this.value = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_world_WorldEvent(world);
        this.commandSender = commandSender;
        this.gameRule = gameRule;
        this.value = value;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static WorldGameRuleChangeEvent build(final World world, @Nullable final CommandSender commandSender, final GameRule<?> gameRule, final String value) {
        WorldGameRuleChangeEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new WorldGameRuleChangeEvent(world, commandSender, gameRule, value);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_world_WorldGameRuleChangeEvent(world, commandSender, gameRule, value);
        }
        return floriumEvent;
    }
}
