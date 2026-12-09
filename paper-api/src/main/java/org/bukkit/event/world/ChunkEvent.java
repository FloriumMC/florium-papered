package org.bukkit.event.world;

import org.bukkit.Chunk;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a Chunk related event
 */
public abstract class ChunkEvent extends WorldEvent {

    protected Chunk chunk;

    protected ChunkEvent(@NotNull final Chunk chunk) {
        super(chunk.getWorld());
        this.chunk = chunk;
    }

    /**
     * Gets the chunk being loaded/unloaded
     *
     * @return Chunk that triggered this event
     */
    @NotNull
    public Chunk getChunk() {
        return this.chunk;
    }

    // Florium - reused per thread and active dispatch depth.

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_world_ChunkEvent(@NotNull final Chunk chunk) {
        this.chunk = null;
        super.floriumInit_org_bukkit_event_world_WorldEvent(chunk.getWorld());
        this.chunk = chunk;
    }
}
