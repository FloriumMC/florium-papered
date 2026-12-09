package io.papermc.paper.event.entity;

import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

/**
 * Called just before an {@link Entity} spawns due to a pattern of blocks being constructed (golems, the wither, etc.)
 * <p>
 * Note: This event is fired before {@link EntitySpawnEvent}, before the entity is added to the world,
 * the success of this event does not guarantee the entity will actually spawn.
 */
@NullMarked
public class EntityConstructEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private List<Block> blocks;
    private boolean cancelled;

    @ApiStatus.Internal
    public EntityConstructEvent(Entity entity, List<Block> blocks) {
        super(entity);
        this.blocks = List.copyOf(blocks);
    }

    /**
     * Get an immutable list of the blocks required for this construction, including
     * any required air blocks.
     *
     * @return the blocks
     */
    public @Unmodifiable List<Block> getBlocks() {
        return this.blocks;
    }

    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    private final java.util.ArrayList<Block> floriumBlocks = new java.util.ArrayList<>();
    private final java.util.List<Block> floriumBlocksView = java.util.Collections.unmodifiableList(this.floriumBlocks);

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<EntityConstructEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_entity_EntityConstructEvent(Entity entity, List<Block> blocks) {
        this.blocks = null;
        this.cancelled = false;
        super.floriumInit_org_bukkit_event_entity_EntityEvent(entity);
        if (blocks != this.floriumBlocksView) {
            this.floriumBlocks.clear();
            for (int i = 0; i < blocks.size(); i++) this.floriumBlocks.add(java.util.Objects.requireNonNull(blocks.get(i)));
        }
        this.blocks = this.floriumBlocksView;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static EntityConstructEvent build(Entity entity, List<Block> blocks) {
        EntityConstructEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new EntityConstructEvent(entity, blocks);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_entity_EntityConstructEvent(entity, blocks);
        }
        return floriumEvent;
    }
}
