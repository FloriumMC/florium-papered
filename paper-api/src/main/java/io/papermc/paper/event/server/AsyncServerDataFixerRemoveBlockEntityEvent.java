package io.papermc.paper.event.server;

import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * This event is emitted by the server when the data fixer is removing a block entity associated with a block
 * due to the block entity type no longer existing in this minecraft version.
 * <p>
 * Notable examples include the removal of the bed block entity in 26.2.
 * <p>
 * <b>WARNING</b>: While this event is prefixed with 'Async' it is executed as part of the chunk loading process.
 * It may hence either execute on the chunk loading worker threads or the servers main thread, if a chunk load
 * is executed there. In either case, heavy or blocking work is <b>strongly</b> discouraged to ensure the
 * server runs smoothly. This is also applicable for the chunk loading worker threads, which the server main thread
 * might be blocking on.
 * Schedule large amount of work into separate thread pools.
 */
@NullMarked
public class AsyncServerDataFixerRemoveBlockEntityEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private Key worldKey;
    private Key blockEntityType;
    private BlockPosition blockPosition;
    private PersistentDataContainerView persistentDataContainerView;

    @ApiStatus.Internal
    public AsyncServerDataFixerRemoveBlockEntityEvent(
        final Key worldKey,
        final Key blockEntityType,
        final BlockPosition blockPosition,
        final PersistentDataContainerView persistentDataContainerView
    ) {
        super(!Bukkit.isPrimaryThread());
        this.worldKey = worldKey;
        this.blockEntityType = blockEntityType;
        this.blockPosition = blockPosition;
        this.persistentDataContainerView = persistentDataContainerView;
    }

    /**
     * {@return the key representing the no longer existing block entity type}
     */
    public Key getBlockEntityType() {
        return blockEntityType;
    }

    /**
     * {@return the key of the world this block entity was removed from}
     *
     * @see org.bukkit.Server#getWorld(Key)
     */
    public Key getWorldKey() {
        return worldKey;
    }

    /**
     * {@return the position of the block entity that was removed}
     */
    public BlockPosition getBlockPosition() {
        return blockPosition;
    }

    /**
     * {@return an immutable view of the persistent data container that was attached to the removed block entity}
     */
    public PersistentDataContainerView getPersistentDataContainerView() {
        return persistentDataContainerView;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<AsyncServerDataFixerRemoveBlockEntityEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_server_AsyncServerDataFixerRemoveBlockEntityEvent(final Key worldKey, final Key blockEntityType, final BlockPosition blockPosition, final PersistentDataContainerView persistentDataContainerView) {
        this.worldKey = null;
        this.blockEntityType = null;
        this.blockPosition = null;
        this.persistentDataContainerView = null;
        super.floriumInit(!Bukkit.isPrimaryThread());
        this.worldKey = worldKey;
        this.blockEntityType = blockEntityType;
        this.blockPosition = blockPosition;
        this.persistentDataContainerView = persistentDataContainerView;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static AsyncServerDataFixerRemoveBlockEntityEvent build(final Key worldKey, final Key blockEntityType, final BlockPosition blockPosition, final PersistentDataContainerView persistentDataContainerView) {
        AsyncServerDataFixerRemoveBlockEntityEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new AsyncServerDataFixerRemoveBlockEntityEvent(worldKey, blockEntityType, blockPosition, persistentDataContainerView);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_server_AsyncServerDataFixerRemoveBlockEntityEvent(worldKey, blockEntityType, blockPosition, persistentDataContainerView);
        }
        return floriumEvent;
    }
}
