package io.redspace.skillcasting.api.event;

import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.cast.CasterId;
import io.redspace.skillcasting.data.cast.CasterRef;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Posted on the game event bus, server side only. {@link Bound} fires for every owner assignment and
 * {@link Ended} exactly once per summon, whatever ends it.
 */
public abstract class SummonEvent extends Event {
    protected Entity summon;
    private final CasterId ownerId;

    protected SummonEvent(Entity summon, CasterId ownerId) {
        this.summon = summon;
        this.ownerId = ownerId;
    }

    public Entity getSummon() {
        return summon;
    }

    public CasterId getOwnerId() {
        return ownerId;
    }

    public @Nullable CasterRef getOwnerRef() {
        return ownerId.resolve(summon.level());
    }

    public @Nullable Entity getOwner() {
        CasterRef owner = getOwnerRef();
        return owner == null ? null : owner.owner();
    }

    /**
     * Fires for a cast's summon before it joins the level. Cancelling skips the spawn; the entity set with
     * {@link #setSummon} is the one that spawns.
     */
    public static class Spawn extends SummonEvent implements ICancellableEvent {
        private final CastContext castContext;
        private int lifetime;

        public Spawn(Entity summon, CasterId ownerId, CastContext castContext, int lifetime) {
            super(summon, ownerId);
            this.castContext = castContext;
            this.lifetime = lifetime;
        }

        public CastContext getCastContext() {
            return castContext;
        }

        public void setSummon(Entity summon) {
            this.summon = summon;
        }

        public int getLifetime() {
            return lifetime;
        }

        public void setLifetime(int lifetime) {
            this.lifetime = lifetime;
        }
    }

    public static class Bound extends SummonEvent {
        private final Source source;

        public Bound(Entity summon, CasterId ownerId, Source source) {
            super(summon, ownerId);
            this.source = source;
        }

        public Source getSource() {
            return source;
        }

        public sealed interface Source permits Cast, Assigned, Transferred {
        }

        public record Cast(CastContext castContext) implements Source {
        }

        public record Assigned() implements Source {
        }

        public record Transferred(CasterId previousOwner) implements Source {
        }
    }

    /**
     * Fires when a summon's end is decided, while the entity is still readable. A dismissed summon may still be
     * playing its unsummon animation.
     */
    public static class Ended extends SummonEvent {
        public enum Reason {
            EXPIRED,
            DISMISSED,
            ANTI_MAGIC,
            LEFT_BEHIND,
            DIED,
            REMOVED
        }

        private final Reason reason;

        public Ended(Entity summon, CasterId ownerId, Reason reason) {
            super(summon, ownerId);
            this.reason = reason;
        }

        public Reason getReason() {
            return reason;
        }
    }
}
