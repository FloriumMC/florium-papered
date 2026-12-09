package org.bukkit.event.server;

import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * An event relating to a registered service. This is called in a {@link
 * org.bukkit.plugin.ServicesManager}
 */
public abstract class ServiceEvent extends ServerEvent {

    private RegisteredServiceProvider<?> provider;

    protected ServiceEvent(@NotNull final RegisteredServiceProvider<?> provider) {
        this.provider = provider;
    }

    @NotNull
    public RegisteredServiceProvider<?> getProvider() {
        return this.provider;
    }

    // Florium - reused per thread and active dispatch depth.

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_server_ServiceEvent(@NotNull final RegisteredServiceProvider<?> provider) {
        this.provider = null;
        super.floriumInit_org_bukkit_event_server_ServerEvent();
        this.provider = provider;
    }
}
