package io.redspace.skillcasting.summon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.skillcasting.data.cast.CasterId;
import io.redspace.skillcasting.registry.SkillcastingAttachments;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class SummonData {
    public enum State {
        ACTIVE,
        // Ended has fired; an animation or death removes the entity
        ENDING,
        // Ended has fired; the next tick discards the entity
        ENDED
    }

    public static final Codec<SummonData> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            CasterId.CODEC.fieldOf("owner").forGetter(SummonData::owner),
            Codec.BOOL.fieldOf("player_owned").forGetter(SummonData::playerOwned),
            Codec.INT.optionalFieldOf("ticks_left").forGetter(data -> Optional.ofNullable(data.ticksLeft)),
            // a summon saved while ending ends silently on load
            Codec.BOOL.optionalFieldOf("ended", false).forGetter(data -> data.state != State.ACTIVE)
    ).apply(builder, (owner, playerOwned, ticksLeft, ended) ->
            new SummonData(owner, playerOwned, ticksLeft.orElse(null), ended ? State.ENDED : State.ACTIVE)));

    private final CasterId owner;
    private final boolean playerOwned;
    private @Nullable Integer ticksLeft;
    private State state;

    public SummonData(CasterId owner, boolean playerOwned) {
        this(owner, playerOwned, null);
    }

    SummonData(CasterId owner, boolean playerOwned, @Nullable Integer lifetime) {
        this(owner, playerOwned, lifetime, State.ACTIVE);
    }

    private SummonData(CasterId owner, boolean playerOwned, @Nullable Integer ticksLeft, State state) {
        this.owner = owner;
        this.playerOwned = playerOwned;
        this.ticksLeft = ticksLeft;
        this.state = state;
    }

    static @Nullable SummonData find(Entity entity) {
        return entity.getExistingData(SkillcastingAttachments.SUMMON_DATA).orElse(null);
    }

    public CasterId owner() {
        return owner;
    }

    public boolean playerOwned() {
        return playerOwned;
    }

    public State state() {
        return state;
    }

    void setState(State state) {
        this.state = state;
    }

    // true when the lifetime runs out
    boolean countDown() {
        if (ticksLeft == null) {
            return false;
        }
        if (ticksLeft <= 1) {
            return true;
        }
        ticksLeft--;
        return false;
    }
}
