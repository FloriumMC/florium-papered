package io.papermc.paper.event.block;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called when a bell is rung.
 *
 * @apiNote use {@link org.bukkit.event.block.BellRingEvent}
 */
public class BellRingEvent extends org.bukkit.event.block.BellRingEvent {

    @ApiStatus.Internal
    public BellRingEvent(@NotNull Block block, @NotNull BlockFace direction, @Nullable Entity entity) {
        super(block, direction, entity);
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<BellRingEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_block_BellRingEvent(@NotNull Block block, @NotNull BlockFace direction, @Nullable Entity entity) {
        super.floriumInit_org_bukkit_event_block_BellRingEvent(block, direction, entity);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static BellRingEvent build(@NotNull Block block, @NotNull BlockFace direction, @Nullable Entity entity) {
        BellRingEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new BellRingEvent(block, direction, entity);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_block_BellRingEvent(block, direction, entity);
        }
        return floriumEvent;
    }
}
