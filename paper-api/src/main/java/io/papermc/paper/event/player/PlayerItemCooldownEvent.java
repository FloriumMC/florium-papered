package io.papermc.paper.event.player;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Fired when a player receives an item cooldown when using an item.
 *
 * @see PlayerItemGroupCooldownEvent for a more general event when applied to a group of items
 */
@NullMarked
public class PlayerItemCooldownEvent extends PlayerItemGroupCooldownEvent {

    private Material type;

    @ApiStatus.Internal
    public PlayerItemCooldownEvent(final Player player, final Material type, final NamespacedKey cooldownGroup, final int cooldown) {
        super(player, cooldownGroup, cooldown);
        this.type = type;
    }

    /**
     * Get the material of the item affected by the cooldown.
     *
     * @return material affected by the cooldown
     */
    public Material getType() {
        return this.type;
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PlayerItemCooldownEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_io_papermc_paper_event_player_PlayerItemCooldownEvent(final Player player, final Material type, final NamespacedKey cooldownGroup, final int cooldown) {
        this.type = null;
        super.floriumInit_io_papermc_paper_event_player_PlayerItemGroupCooldownEvent(player, cooldownGroup, cooldown);
        this.type = type;
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PlayerItemCooldownEvent build(final Player player, final Material type, final NamespacedKey cooldownGroup, final int cooldown) {
        PlayerItemCooldownEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PlayerItemCooldownEvent(player, type, cooldownGroup, cooldown);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_io_papermc_paper_event_player_PlayerItemCooldownEvent(player, type, cooldownGroup, cooldown);
        }
        return floriumEvent;
    }
}
