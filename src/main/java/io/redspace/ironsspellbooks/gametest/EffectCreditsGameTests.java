package io.redspace.ironsspellbooks.gametest;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.effect.EffectCredits;
import io.redspace.skillcasting.cast.CasterId;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Map;
import java.util.SequencedMap;

@GameTestHolder(IronsSpellbooks.MODID)
@PrefixGameTestTemplate(false)
public class EffectCreditsGameTests {
    @GameTest(template = "floor_5x5")
    public static void stacksPerCasterSurviveReload(GameTestHelper helper) {
        LivingEntity victim = golem(helper);
        CasterId first = CasterId.entity(husk(helper));
        CasterId second = CasterId.entity(husk(helper));
        EffectCredits.addStacks(victim, slowness(), first, 1);
        EffectCredits.addStacks(victim, slowness(), second, 2);
        EffectCredits.addStacks(victim, slowness(), first, 3);
        CompoundTag tag = new CompoundTag();
        victim.save(tag);
        victim.discard();
        LivingEntity reloaded = (LivingEntity) EntityType.loadEntityRecursive(tag, helper.getLevel(), entity -> entity);
        SequencedMap<CasterId, Integer> stacks = EffectCredits.getStacks(reloaded, MobEffects.MOVEMENT_SLOWDOWN);
        helper.assertTrue(stacks.equals(Map.of(first, 4, second, 2)), "each caster keeps its own count");
        helper.assertTrue(stacks.lastEntry().getKey().equals(first), "the last caster to add stacks is the latest");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void creditsEndWithTheirEffect(GameTestHelper helper) {
        LivingEntity victim = golem(helper);
        CasterId caster = CasterId.entity(husk(helper));
        EffectCredits.addStacks(victim, slowness(), caster, 1);
        EffectCredits.addStacks(victim, glowing(), caster, 1);
        victim.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        helper.assertTrue(EffectCredits.getStacks(victim, MobEffects.MOVEMENT_SLOWDOWN).isEmpty(), "credit ends with its effect");
        helper.assertTrue(EffectCredits.getStacks(victim, MobEffects.GLOWING).equals(Map.of(caster, 1)), "another effect keeps its credit");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void immuneVictimGivesNoCredit(GameTestHelper helper) {
        LivingEntity victim = husk(helper);
        EffectCredits.addStacks(victim, new MobEffectInstance(MobEffects.POISON, 200), CasterId.entity(golem(helper)), 1);
        helper.assertTrue(EffectCredits.getStacks(victim, MobEffects.POISON).isEmpty(), "an immune victim gives no credit");
        helper.succeed();
    }

    @GameTest(template = "floor_5x5")
    public static void stacksCanBeAddedDuringALoop(GameTestHelper helper) {
        LivingEntity victim = golem(helper);
        CasterId first = CasterId.entity(husk(helper));
        CasterId second = CasterId.entity(husk(helper));
        EffectCredits.addStacks(victim, slowness(), first, 1);
        EffectCredits.addStacks(victim, slowness(), second, 1);
        EffectCredits.getStacks(victim, MobEffects.MOVEMENT_SLOWDOWN)
                .forEach((caster, stacks) -> EffectCredits.addStacks(victim, slowness(), caster, 1));
        helper.assertTrue(EffectCredits.getStacks(victim, MobEffects.MOVEMENT_SLOWDOWN).equals(Map.of(first, 2, second, 2)), "each caster gains one stack");
        helper.succeed();
    }

    private static LivingEntity golem(GameTestHelper helper) {
        return helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, 3, 2, 3);
    }

    private static LivingEntity husk(GameTestHelper helper) {
        return helper.spawnWithNoFreeWill(EntityType.HUSK, 1, 2, 1);
    }

    private static MobEffectInstance slowness() {
        return new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200);
    }

    private static MobEffectInstance glowing() {
        return new MobEffectInstance(MobEffects.GLOWING, 200);
    }
}
