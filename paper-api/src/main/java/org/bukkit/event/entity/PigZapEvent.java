package org.bukkit.event.entity;

import com.destroystokyo.paper.event.entity.EntityZapEvent;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Pig;
import org.bukkit.entity.PigZombie;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * Stores data for pigs being zapped
 *
 * @apiNote use {@link EntityZapEvent}
 */
public class PigZapEvent extends EntityZapEvent {

    @ApiStatus.Internal
    public PigZapEvent(@NotNull final Pig pig, @NotNull final LightningStrike bolt, @NotNull final PigZombie zombifiedPiglin) {
        super(pig, bolt, zombifiedPiglin);
    }

    @NotNull
    @Override
    public Pig getEntity() {
        return (Pig) this.entity;
    }

    /**
     * Gets the bolt which is striking the pig.
     *
     * @return lightning entity
     * @apiNote use {@link EntityZapEvent#getBolt()}
     */
    @NotNull
    public LightningStrike getLightning() {
        return super.getBolt();
    }

    /**
     * Gets the zombified piglin that will replace the pig, provided the event is
     * not cancelled first.
     *
     * @return resulting entity
     * @apiNote use {@link EntityZapEvent#getReplacementEntity()}
     */
    @NotNull
    public PigZombie getPigZombie() {
        return (PigZombie) super.getReplacementEntity();
    }

    @Override
    public boolean isCancelled() {
        return super.isCancelled();
    }

    @Override
    public void setCancelled(boolean cancel) {
        super.setCancelled(cancel);
    }

    // Florium - reused per thread and active dispatch depth.
    private static final dev.florium.events.EventInstance<PigZapEvent> INSTANCE = new dev.florium.events.EventInstance<>();

    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumInit_org_bukkit_event_entity_PigZapEvent(@NotNull final Pig pig, @NotNull final LightningStrike bolt, @NotNull final PigZombie zombifiedPiglin) {
        super.floriumInit_com_destroystokyo_paper_event_entity_EntityZapEvent(pig, bolt, zombifiedPiglin);
    }

    /**
     * Builds a reused event. Its data remains valid until this thread builds the next
     * event of this type outside the current dispatch. Nested dispatches use separate instances.
     */
    @org.jetbrains.annotations.NotNull
    public static PigZapEvent build(@NotNull final Pig pig, @NotNull final LightningStrike bolt, @NotNull final PigZombie zombifiedPiglin) {
        PigZapEvent floriumEvent = INSTANCE.acquire();
        if (floriumEvent == null) {
            floriumEvent = new PigZapEvent(pig, bolt, zombifiedPiglin);
            INSTANCE.retain(floriumEvent);
        } else {
            floriumEvent.floriumInit_org_bukkit_event_entity_PigZapEvent(pig, bolt, zombifiedPiglin);
        }
        return floriumEvent;
    }
}
