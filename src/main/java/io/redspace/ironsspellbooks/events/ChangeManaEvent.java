package io.redspace.ironsspellbooks.events;

import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.data.ManaChangeSource;
import io.redspace.skillcasting.api.event.BuildCastContextEvent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Posted before {@link MagicData#addMana} applies. Cancel to keep the current mana.
 * To change what a cast costs, mutate {@code MANA_COST} in {@link BuildCastContextEvent.Post}.
 */
public class ChangeManaEvent extends PlayerEvent implements ICancellableEvent {
    private final ManaChangeSource source;
    private float amount;

    public ChangeManaEvent(ServerPlayer player, ManaChangeSource source, float amount) {
        super(player);
        this.source = source;
        this.amount = amount;
    }

    public ManaChangeSource getSource() {
        return source;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }
}
