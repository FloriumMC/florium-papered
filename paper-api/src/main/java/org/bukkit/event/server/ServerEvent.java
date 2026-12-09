package org.bukkit.event.server;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;

/**
 * Miscellaneous server events
 */
public abstract class ServerEvent extends Event {

    public ServerEvent() {
        super(!Bukkit.isPrimaryThread()); // Paper
    }

    public ServerEvent(boolean isAsync) {
        super(isAsync);
    }

    // Florium - reused per thread and active dispatch depth.

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_server_ServerEvent() {
        super.floriumInit(!Bukkit.isPrimaryThread()); // Paper
    }

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_server_ServerEvent(boolean isAsync) {
        super.floriumInit(isAsync);
    }
}
