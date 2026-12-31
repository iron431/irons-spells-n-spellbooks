package io.redspace.ironsspellbooks.gametest;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.effect.ImmolateEffect;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

// each test has its own batch because the explosion reaches past the 5x5 floor
@GameTestHolder(IronsSpellbooks.MODID)
@PrefixGameTestTemplate(false)
public class ImmolateGameTests {
    @GameTest(template = "floor_5x5", batch = "immolateReload")
    public static void immolateCreditSurvivesReload(GameTestHelper helper) {
        Mob attacker = helper.spawnWithNoFreeWill(EntityType.HUSK, 1, 2, 1);
        Mob victim = immolatedGolem(helper, attacker);
        CompoundTag tag = new CompoundTag();
        victim.save(tag);
        victim.discard();
        LivingEntity reloaded = (LivingEntity) EntityType.loadEntityRecursive(tag, helper.getLevel(), entity -> entity);
        helper.getLevel().addFreshEntity(reloaded);
        helper.succeedWhen(() -> helper.assertTrue(reloaded.getLastHurtByMob() == attacker, "the attacker is credited after a reload"));
    }

    @GameTest(template = "floor_5x5", batch = "immolateDeparted")
    public static void immolateExplodesWithoutDepartedAttacker(GameTestHelper helper) {
        Mob attacker = helper.spawnWithNoFreeWill(EntityType.HUSK, 1, 2, 1);
        Mob victim = immolatedGolem(helper, attacker);
        attacker.discard();
        helper.runAfterDelay(5, () -> {
            DamageSource source = victim.getLastDamageSource();
            helper.assertTrue(source != null && source.is(ISSDamageTypes.FIRE_MAGIC), "immolate has not exploded");
            helper.assertTrue(source.getEntity() == null, "a departed attacker is not held");
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5", batch = "immolateEnded")
    public static void immolateCreditEndsWithTheEffect(GameTestHelper helper) {
        Mob attacker = helper.spawnWithNoFreeWill(EntityType.HUSK, 1, 2, 1);
        Mob victim = immolatedGolem(helper, attacker);
        victim.removeEffect(MobEffectRegistry.IMMOLATE);
        immolate(victim, null);
        helper.runAfterDelay(5, () -> {
            DamageSource source = victim.getLastDamageSource();
            helper.assertTrue(source != null && source.is(ISSDamageTypes.FIRE_MAGIC), "immolate has not exploded");
            helper.assertTrue(source.getEntity() == null, "an earlier attacker gets no credit");
            helper.succeed();
        });
    }

    @GameTest(template = "floor_5x5", batch = "immolateChain")
    public static void immolateChainsOneTickApart(GameTestHelper helper) {
        Mob attacker = helper.spawnWithNoFreeWill(EntityType.HUSK, 1, 2, 1);
        Mob first = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, 3, 2, 3);
        Mob second = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, 1, 2, 3);
        for (int i = 1; i < ImmolateEffect.STACKS_REQUIRED; i++) {
            ImmolateEffect.addImmolateStack(second, attacker);
        }
        immolate(first, attacker);
        long[] explodedAt = new long[2];
        helper.onEachTick(() -> {
            if (explodedAt[0] == 0 && !first.hasEffect(MobEffectRegistry.IMMOLATE)) {
                explodedAt[0] = helper.getTick();
            }
            if (explodedAt[1] == 0 && !second.hasEffect(MobEffectRegistry.IMMOLATE)) {
                explodedAt[1] = helper.getTick();
            }
        });
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(explodedAt[0] != 0 && explodedAt[1] != 0, "both explode");
            helper.assertTrue(explodedAt[1] - explodedAt[0] == 1, "exploded " + (explodedAt[1] - explodedAt[0]) + " ticks apart");
            helper.succeed();
        });
    }

    private static Mob immolatedGolem(GameTestHelper helper, Entity attacker) {
        Mob golem = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, 3, 2, 3);
        immolate(golem, attacker);
        return golem;
    }

    private static void immolate(Mob victim, @Nullable Entity attacker) {
        for (int i = 0; i < ImmolateEffect.STACKS_REQUIRED; i++) {
            ImmolateEffect.addImmolateStack(victim, attacker);
        }
    }
}
