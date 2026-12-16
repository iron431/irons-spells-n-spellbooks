package io.redspace.skillcasting.relation;

import io.redspace.skillcasting.config.SkillcastingServerConfig;
import io.redspace.skillcasting.data.cast.CasterId;
import io.redspace.skillcasting.summon.SummonHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.Nullable;

// declared from friendliest to most hostile; the helpers compare by this order
public enum Allyship {
    FRIEND,
    NEUTRAL,
    HOSTILE;

    // owner links can form a loop
    private static final int MAX_CHAIN_LENGTH = 16;

    private static boolean canAttackOwnSummons() {
        return SkillcastingServerConfig.SPEC.isLoaded() && SkillcastingServerConfig.CAN_ATTACK_OWN_SUMMONS.get();
    }

    public static Allyship allyshipBetween(@Nullable Entity actor, Entity recipient) {
        if (actor == null) {
            return NEUTRAL;
        }
        Entity actorRoot = resolveOwnerChain(actor);
        Entity recipientRoot = resolveOwnerChain(recipient);
        if (isSameOwner(actorRoot, recipientRoot)) {
            if (!canAttackOwnSummons() || recipient == actorRoot || recipientRoot != actorRoot) {
                return FRIEND;
            }
            // owners and their spells may strike what they own when configured, never the reverse
            boolean actsAsOwner = actor == actorRoot || (actor instanceof TraceableEntity spell && spell.getOwner() == actorRoot);
            if (!actsAsOwner) {
                return FRIEND;
            }
            return NEUTRAL;
        }
        if (actor.isPassengerOfSameVehicle(recipient) || actorRoot.isPassengerOfSameVehicle(recipientRoot)) {
            return FRIEND;
        }
        if (actorRoot instanceof Player && recipientRoot instanceof Player && !isPvpAllowed(actorRoot)) {
            return FRIEND;
        }
        Team actorTeam = actorRoot.getTeam();
        Team recipientTeam = recipientRoot.getTeam();
        if (actorTeam != null && recipientTeam != null) {
            if (actorTeam != recipientTeam) {
                return HOSTILE;
            }
            return actorTeam.isAllowFriendlyFire() ? NEUTRAL : FRIEND;
        }
        // after teams, because vanilla allies teammates even with friendly fire on
        if (actorRoot.isAlliedTo(recipientRoot) || recipientRoot.isAlliedTo(actorRoot)) {
            return FRIEND;
        }
        // check enemy alignment when dealing with living characters, otherwise return neutral
        boolean opposingSides = actorRoot instanceof LivingEntity && recipientRoot instanceof LivingEntity
                && (actorRoot instanceof Enemy) != (recipientRoot instanceof Enemy);
        if (opposingSides || isAggressiveTowards(actor, recipientRoot) || isAggressiveTowards(recipient, actorRoot)) {
            return HOSTILE;
        }
        return NEUTRAL;
    }

    public static boolean canHurt(@Nullable Entity actor, Entity recipient) {
        return allyshipBetween(actor, recipient).compareTo(NEUTRAL) >= 0;
    }

    public static boolean canHurt(DamageSource source, Entity recipient) {
        Entity actor = source.getEntity();
        Entity direct = source.getDirectEntity();
        // when both entities have the same owner, or the owner is missing,
        // perform the ally check between the entities themselves, since owners are allowed to (sometimes) damage their own summons
        if (direct != null && (actor == null || isSameOwner(resolveOwnerChain(direct), resolveOwnerChain(actor)))) {
            actor = direct;
        }
        return canHurt(actor, recipient);
    }

    public static boolean canHeal(@Nullable Entity actor, Entity recipient) {
        return allyshipBetween(actor, recipient).compareTo(NEUTRAL) <= 0;
    }

    public static boolean canTarget(@Nullable Entity actor, Entity recipient) {
        return allyshipBetween(actor, recipient) == HOSTILE;
    }

    public static boolean allowsTargetChangeTo(LivingEntity entity, LivingEntity newTarget) {
        if (!SummonHelper.isSummon(entity) && SummonHelper.isSummon(newTarget) && newTarget instanceof Enemy) {
            boolean targetingEntity = newTarget instanceof Mob mob && entity.equals(mob.getTarget());
            if (!targetingEntity) {
                return false;
            }
        }
        if (SummonHelper.isSummon(entity) && SummonHelper.isSummon(newTarget)) {
            // a summon may join a fight its owner is in
            boolean fighting = entity.getLastHurtMob() == newTarget || entity.getLastHurtByMob() == newTarget
                    || (resolveOwnerChain(entity) instanceof LivingEntity owner && (owner.getLastHurtMob() == newTarget || owner.getLastHurtByMob() == newTarget));
            if (!canTarget(entity, newTarget) && !(fighting && canHurt(entity, newTarget))) {
                return false;
            }
        }
        return true;
    }

    public static Entity resolveOwnerChain(Entity entity) {
        Entity root = entity;
        for (int i = 0; i <= MAX_CHAIN_LENGTH; i++) {
            Entity owner = getOwnerOf(root);
            if (owner == null) {
                return root;
            }
            root = owner;
        }
        return entity;
    }

    public static boolean decidesAlliance(Entity self, Entity other) {
        if (!SummonHelper.isSummon(self) && !SummonHelper.isSummon(other)) {
            return false;
        }
        Entity selfRoot = resolveOwnerChain(self);
        Entity otherRoot = resolveOwnerChain(other);
        if (isSameOwner(selfRoot, otherRoot)) {
            return true;
        }
        return selfRoot != self || otherRoot != other;
    }

    // summons are allied as their roots are
    public static boolean alliedThroughOwners(Entity self, Entity other) {
        Entity selfRoot = resolveOwnerChain(self);
        Entity otherRoot = resolveOwnerChain(other);
        if (isSameOwner(selfRoot, otherRoot)) {
            return true;
        }
        return selfRoot.isAlliedTo(otherRoot);
    }

    // summons of one block or virtual owner have no entity owner to share
    private static boolean isSameOwner(Entity owner, Entity otherOwner) {
        return owner == otherOwner
                || SummonHelper.haveSameOwner(owner, otherOwner) && !(SummonHelper.getOwnerId(owner) instanceof CasterId.Entity);
    }

    private static @Nullable Entity getOwnerOf(Entity entity) {
        Entity summoner = SummonHelper.getOwner(entity);
        if (summoner != null) {
            return summoner;
        }
        if (entity instanceof OwnableEntity ownable) {
            return ownable.getOwner();
        }
        if (entity instanceof TraceableEntity traceable) {
            return traceable.getOwner();
        }
        return null;
    }

    private static boolean isAggressiveTowards(Entity entity, Entity otherOwner) {
        return isOwnerOf(otherOwner, getMobTarget(entity)) || isOwnerOf(otherOwner, getNeutralAngerTarget(entity))
                || (entity instanceof NeutralMob neutral && otherOwner instanceof Player && neutral.isAngryAtAllPlayers(entity.level()));
    }

    private static boolean isOwnerOf(Entity owner, @Nullable Entity entity) {
        return entity != null && isSameOwner(resolveOwnerChain(entity), owner);
    }

    private static @Nullable Entity getMobTarget(Entity entity) {
        return entity instanceof Mob mob ? mob.getTarget() : null;
    }

    private static @Nullable Entity getNeutralAngerTarget(Entity entity) {
        if (entity instanceof NeutralMob neutral && neutral.isAngry() && neutral.getPersistentAngerTarget() != null
                && entity.level() instanceof ServerLevel level) {
            return level.getEntity(neutral.getPersistentAngerTarget());
        }
        return null;
    }

    private static boolean isPvpAllowed(Entity entity) {
        MinecraftServer server = entity.getServer();
        return server == null || server.isPvpAllowed();
    }
}
