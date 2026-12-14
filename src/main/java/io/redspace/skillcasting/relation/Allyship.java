package io.redspace.skillcasting.relation;

import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.config.ServerConfigs;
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

    public static Allyship allyshipBetween(@Nullable Entity actor, Entity recipient) {
        if (actor == null) {
            return NEUTRAL;
        }
        Entity actorRoot = resolveOwnerChain(actor);
        Entity recipientRoot = resolveOwnerChain(recipient);
        if (actorRoot == recipientRoot) {
            if (!canAttackOwnSummons()) {
                return FRIEND;
            }
            if (recipient == actorRoot) {
                return FRIEND;
            }
            boolean isOwnerProjectile = !(actor instanceof LivingEntity) && ownerOf(actor) == actorRoot;
            if (actor != actorRoot && !isOwnerProjectile) {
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
        if (direct != null && (actor == null || resolveOwnerChain(direct) == resolveOwnerChain(actor))) {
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

    public static Entity resolveOwnerChain(Entity entity) {
        Entity root = entity;
        for (int i = 0; i <= MAX_CHAIN_LENGTH; i++) {
            Entity owner = ownerOf(root);
            if (owner == null) {
                return root;
            }
            root = owner;
        }
        return entity;
    }

    private static @Nullable Entity ownerOf(Entity entity) {
        Entity summoner = SummonManager.getOwner(entity);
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
        return hasSameOwner(getMobTarget(entity), otherOwner) || hasSameOwner(getNeutralAngerTarget(entity), otherOwner)
                || (entity instanceof NeutralMob neutral && otherOwner instanceof Player && neutral.isAngryAtAllPlayers(entity.level()));
    }

    private static boolean hasSameOwner(@Nullable Entity entity, Entity owner) {
        return entity != null && resolveOwnerChain(entity) == owner;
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

    // a client has no server config until it joins a world
    private static boolean canAttackOwnSummons() {
        return ServerConfigs.SPEC.isLoaded() && ServerConfigs.CAN_ATTACK_OWN_SUMMONS.get();
    }
}
