package io.redspace.ironsspellbooks.damage;

import io.redspace.ironsspellbooks.api.entity.NoKnockbackProjectile;
import io.redspace.ironsspellbooks.api.events.SpellDamageEvent;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import io.redspace.ironsspellbooks.entity.mobs.keeper.KeeperEntity;
import io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss.FireBossEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;

@EventBusSubscriber
public class DamageSources {
    public static DamageSource get(Level level, ResourceKey<DamageType> damageType) {
        return level.damageSources().source(damageType);
    }

    public static Holder<DamageType> getHolderFromResource(Entity entity, ResourceKey<DamageType> damageTypeResourceKey) {
        var option = entity.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).get(damageTypeResourceKey);
        if (option.isPresent()) {
            return option.get();
        } else {
            return entity.level().damageSources().genericKill().typeHolder();
        }
    }

    public static boolean applyDamage(Entity target, float baseAmount, DamageSource damageSource) {
        if (target instanceof LivingEntity livingTarget && damageSource instanceof SpellDamageSource spellDamageSource) {
            var e = new SpellDamageEvent(livingTarget, baseAmount, spellDamageSource);
            if (NeoForge.EVENT_BUS.post(e).isCanceled()) {
                return false;
            }
            baseAmount = e.getAmount();
            float adjustedDamage = baseAmount * getResist(livingTarget, spellDamageSource.spell.getSchoolType());
            if (damageSource.getDirectEntity() instanceof NoKnockbackProjectile) {
                ignoreNextKnockback(livingTarget);
            }
            if (damageSource.getEntity() instanceof LivingEntity livingAttacker) {
                if (isFriendlyFireBetween(livingAttacker, livingTarget)) {
                    return false;
                }
                livingAttacker.setLastHurtMob(target);
            }
            return livingTarget.level() instanceof ServerLevel serverLevel && livingTarget.hurtServer(serverLevel, damageSource, adjustedDamage);
        } else {
            return target.level() instanceof ServerLevel serverLevel && target.hurtServer(serverLevel, damageSource, baseAmount);
        }
    }

    private static final HashMap<UUID, Integer> knockbackImmunes = new HashMap<>();

    public static void ignoreNextKnockback(LivingEntity livingEntity) {
        if (!(livingEntity.level() instanceof ServerLevel serverLevel)) return;
        int tickCount = serverLevel.getServer().getTickCount();
        knockbackImmunes.entrySet().removeIf(entry -> tickCount - entry.getValue() >= 10);
        knockbackImmunes.put(livingEntity.getUUID(), tickCount);
    }

    @SubscribeEvent
    public static void cancelKnockback(LivingKnockBackEvent event) {
        var entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel)) return;
        if (knockbackImmunes.containsKey(entity.getUUID())) {
            if (serverLevel.getServer().getTickCount() - knockbackImmunes.get(entity.getUUID()) <= 1) event.setCanceled(true);
            knockbackImmunes.remove(entity.getUUID());
        }
    }

    @SubscribeEvent
    public static void postHitEffects(LivingDamageEvent.Post event) {
        var damageSource = event.getSource();
        if (damageSource instanceof SpellDamageSource spellDamageSource && spellDamageSource.hasPostHitEffects()) {
            float actualDamage = event.getHealthDamage();
            var target = event.getEntity();
            var attacker = event.getSource().getEntity();
            if (attacker instanceof LivingEntity livingAttacker) {
                if (spellDamageSource.getLifestealPercent() > 0) {
                    livingAttacker.heal(spellDamageSource.getLifestealPercent() * actualDamage);
                }
            }
            if (spellDamageSource.getFreezeTicks() > 0 && target.canFreeze()) {
                //Freeze ticks count down by 2, so we * 2 so the spell damages source can be dumb
                target.setTicksFrozen(target.getTicksFrozen() + spellDamageSource.getFreezeTicks() * 2);
            }
            if (spellDamageSource.getFireTime() > 0 && target instanceof LivingEntity) {
                target.igniteForTicks(spellDamageSource.getFireTime());
            }
        }
    }

    @SubscribeEvent
    public static void preHitEffects(LivingIncomingDamageEvent event) {
        var damageSource = event.getSource();
        if (damageSource instanceof SpellDamageSource spellDamageSource) {
            if (spellDamageSource.getIFrames() >= 0) {
                event.getContainer().setPostAttackInvulnerabilityTicks(spellDamageSource.getIFrames());
            }
        }
        IMagicSummon fromSummon = damageSource.getDirectEntity() instanceof IMagicSummon summon ? summon : damageSource.getEntity() instanceof IMagicSummon summon ? summon : null;
        if (fromSummon != null) {
            var summoner = fromSummon.getSummoner();
            if (summoner != null && summoner.getUUID().equals(event.getEntity().getUUID())) {
                event.setCanceled(true);
                return;
            }
            if (summoner instanceof LivingEntity livingSummoner) {
                // 26.3 rejects negative incoming damage amounts. Clamp summon scaling at zero so a malformed/negative attribute cannot crash entity ticking.\r\nevent.setAmount(Math.max(0.0F, event.getAmount() * (float) livingSummoner.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE)));
            }
        }
    }

    public static boolean isTyrosSummonAlly(@Nullable Entity first, @Nullable Entity second) {
        return (first instanceof FireBossEntity && second instanceof KeeperEntity secondKeeper && secondKeeper.isSummoned()) || (second instanceof FireBossEntity && first instanceof KeeperEntity firstKeeper && firstKeeper.isSummoned());
    }
    public static boolean isFriendlyFireBetween(@Nullable Entity attacker, @Nullable Entity target) {
        if (attacker == null || target == null) {
            return false;
        }
        if (isTyrosSummonAlly(attacker, target)) {
            return true;
        }
        if (attacker instanceof IMagicSummon summon) {
            var tmp = summon.getSummoner();
            if (tmp != null) {
                attacker = tmp;
            }
        }
        if (target instanceof IMagicSummon summon) {
            var tmp = summon.getSummoner();
            if (tmp != null) {
                target = tmp;
            }
        }
        if (attacker.isPassengerOfSameVehicle(target)) {
            return true;
        }
        if (attacker instanceof Player playerAttacker && target instanceof Player playertarget
                && !playerAttacker.canHarmPlayer(playertarget)) {
            return true;
        }
        var team = attacker.getTeam();
        if (team != null) {
            return team.isAlliedTo(target.getTeam()) && !team.isAllowFriendlyFire();
        }
        //We already manually checked for teams, so this will only return true for any overrides (such as summons)
        return attacker.isAlliedTo(target);
    }

    /**
     * Returns the resistance multiplier of the entity. (If they are resistant, the value is < 1)
     */
    public static float getResist(LivingEntity entity, SchoolType damageSchool) {
        var baseResist = entity.getAttributeValue(AttributeRegistry.SPELL_RESIST);
        if (damageSchool == null)
            return 2 - (float) Utils.softCapFormula(baseResist);
        else
            return 2 - (float) Utils.softCapFormula(damageSchool.getResistanceFor(entity) * baseResist);
    }
}
