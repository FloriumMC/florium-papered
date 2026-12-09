package dev.florium.events;

import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.jetbrains.annotations.ApiStatus;

/** Lazily initializes immutable defaults after Bukkit's registries are available. */
@ApiStatus.Internal
public final class EventDefaults {
    private EventDefaults() {
    }

    public static DamageSource genericDamageSource() {
        return GenericDamageSource.INSTANCE;
    }

    private static final class GenericDamageSource {
        private static final DamageSource INSTANCE = DamageSource.builder(DamageType.GENERIC).build();
    }
}
