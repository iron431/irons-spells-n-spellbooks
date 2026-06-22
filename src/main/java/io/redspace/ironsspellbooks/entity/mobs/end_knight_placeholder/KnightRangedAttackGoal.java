package io.redspace.ironsspellbooks.entity.mobs.end_knight_placeholder;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.entity.mobs.wizards.GenericAnimatedWarlockAttackGoal;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;

public class KnightRangedAttackGoal extends GenericAnimatedWarlockAttackGoal<EndKnightEntity> {
    public KnightRangedAttackGoal(EndKnightEntity abstractSpellCastingMob, double pSpeedModifier, int minAttackInterval, int maxAttackInterval) {
        super(abstractSpellCastingMob, pSpeedModifier, 140, 240);
        setMeleeAttackInverval(minAttackInterval, maxAttackInterval);
    }

    protected CrossbowState crossbowState;

    @Override
    public void tick() {
        this.crossbowState = evaluateCrossbowState();
        mob.setChargingCrossbow(crossbowState == CrossbowState.CHARGING);
        super.tick();
    }

    @Override
    protected void handleAttackLogic(double distanceSquared) {
        this.wantsToMelee = crossbowState == CrossbowState.ABSENT;
        super.handleAttackLogic(distanceSquared);
//        if (mob.distanceToSqr(target) > 8 * 8 || (mob.distanceToSqr(target) > 3 * 3 && mob.getRandom().nextBoolean())) {
//            shackleCooldown--;
//        }
//        if (shackleCooldown <= 0 && mob.distanceToSqr(target) > 3 * 3) {
//            mob.initiateCastSpell(SpellRegistry.ARCANE_SHACKLE_SPELL.get(), 1);
//            shackleCooldown = 200;
//        }
        if (crossbowState == CrossbowState.ABSENT) {
            return;
        } else if (crossbowState == CrossbowState.UNCHARGED && distanceSquared < spellcastingRangeSqr * 1.2 * 1.2) {
            mob.startUsingItem(InteractionHand.MAIN_HAND);
        } else if (crossbowState == CrossbowState.CHARGING && mob.getTicksUsingItem() > CrossbowItem.getChargeDuration(mob.getWeaponItem(), mob)) {
            this.mob.releaseUsingItem(); // loads on its own
            resetMeleeAttackInterval(distanceSquared);
        } else if (crossbowState == CrossbowState.READY_TO_ATTACK && hasLineOfSight && --this.meleeAttackDelay <= 0) {
            this.mob.performCrossbowAttack(mob, 1.5f);
            resetMeleeAttackInterval(distanceSquared);
        }
    }

    @Override
    protected void resetMeleeAttackInterval(double distanceSquared) {
        this.meleeAttackDelay = Mth.lerpInt(mob.getRandom().nextFloat(), meleeAttackIntervalMin, meleeAttackIntervalMax );
    }

    @Override
    public void start() {
        super.start();
        this.meleeAttackDelay = 1;
    }

    @Override
    protected void doSpellAction() {
        mob.initiateCastSpell(SpellRegistry.ARCANE_SHACKLE_SPELL.get(), 1);
    }

    @Override
    public void stop() {
        super.stop();
        // cleanup potential crossbow state
        mob.stopUsingItem();
        mob.setChargingCrossbow(false);
    }

    protected CrossbowState evaluateCrossbowState() {
        ItemStack stack = mob.getWeaponItem();
        if (!(stack.getItem() instanceof CrossbowItem)) {
            return CrossbowState.ABSENT;
        }
        if (!mob.isUsingItem() && stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).isEmpty()) {
            return CrossbowState.UNCHARGED;
        }
        if (mob.isUsingItem()) {
            return CrossbowState.CHARGING;
        }
        return CrossbowState.READY_TO_ATTACK;
    }

    @Override
    protected void doMovement(double distanceSquared) {
        this.wantsToMelee = crossbowState == CrossbowState.ABSENT;
        super.doMovement(distanceSquared);
    }

    @Override
    public void playSwingSound() {
        mob.playSound(SoundRegistry.KEEPER_SWING.get(), 1, Mth.randomBetweenInclusive(mob.getRandom(), 9, 13) * .1f);
    }

    protected enum CrossbowState {
        ABSENT,
        UNCHARGED,
        CHARGING,
        READY_TO_ATTACK;
    }
}
