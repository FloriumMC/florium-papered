package org.bukkit.event.entity;

import io.papermc.paper.event.entity.EntityDyeEvent;
import org.bukkit.DyeColor;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called when a sheep's wool is dyed
 */
public class SheepDyeWoolEvent extends EntityDyeEvent {

    @ApiStatus.Internal
    public SheepDyeWoolEvent(@NotNull final Sheep sheep, @NotNull final DyeColor color) {
        this(sheep, color, null);
    }

    @ApiStatus.Internal
    public SheepDyeWoolEvent(@NotNull final Sheep sheep, @NotNull final DyeColor color, @Nullable Player player) {
        super(sheep, color, player);
    }

    @NotNull
    @Override
    public Sheep getEntity() {
        return (Sheep) this.entity;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<SheepDyeWoolEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_SheepDyeWoolEvent(@NotNull final Sheep sheep, @NotNull final DyeColor color) {
        this.floriumInit_org_bukkit_event_entity_SheepDyeWoolEvent(sheep, color, null);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static SheepDyeWoolEvent build(@NotNull final Sheep sheep, @NotNull final DyeColor color) {
        SheepDyeWoolEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new SheepDyeWoolEvent(sheep, color);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_SheepDyeWoolEvent(sheep, color);
        }
        return floriumEvent;
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_SheepDyeWoolEvent(@NotNull final Sheep sheep, @NotNull final DyeColor color, @Nullable Player player) {
        super.floriumInit_io_papermc_paper_event_entity_EntityDyeEvent(sheep, color, player);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static SheepDyeWoolEvent build(@NotNull final Sheep sheep, @NotNull final DyeColor color, @Nullable Player player) {
        SheepDyeWoolEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new SheepDyeWoolEvent(sheep, color, player);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_SheepDyeWoolEvent(sheep, color, player);
        }
        return floriumEvent;
    }
}
