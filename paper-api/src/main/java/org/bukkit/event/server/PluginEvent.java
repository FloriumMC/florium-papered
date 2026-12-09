package org.bukkit.event.server;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

/**
 * Used for plugin enable and disable events
 */
public abstract class PluginEvent extends ServerEvent {

    private Plugin plugin;

    protected PluginEvent(@NotNull final Plugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Gets the plugin involved in this event
     *
     * @return Plugin for this event
     */
    @NotNull
    public Plugin getPlugin() {
        return this.plugin;
    }

    // Florium - reused per thread and active dispatch depth.

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_server_PluginEvent(@NotNull final Plugin plugin) {
        this.plugin = null;
        super.floriumInit_org_bukkit_event_server_ServerEvent();
        this.plugin = plugin;
    }
}
