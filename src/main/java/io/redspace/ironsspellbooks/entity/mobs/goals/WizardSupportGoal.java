package io.redspace.ironsspellbooks.entity.mobs.goals;

import io.redspace.skillcasting.registry.SkillRegistry;
import io.redspace.skillcasting.util.SkillcastingUtils;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.mobs.SupportMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.skillcasting.data.cast.CastEndReason;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.AbstractSkill;
import io.redspace.skillcasting.data.SkillcastingData;
import io.redspace.skillcasting.data.component.TargetedEntitiesData;
import io.redspace.skillcasting.data.resolver.MobAimDirectionResolver;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.lifecycle.SkillcastingManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class WizardSupportGoal<T extends PathfinderMob & SupportMob> extends Goal {
    protected final T mob;
    protected LivingEntity target;
    protected final double speedModifier;
    protected final int attackIntervalMin;
    protected final int attackIntervalMax;
    protected final float attackRadius;
    protected final float attackRadiusSqr;

    protected boolean hasLineOfSight;
    protected int seeTime = 0;
    protected int attackTime = 0;

    protected boolean isFlying;

    protected final ArrayList<AbstractSkill> healingSpells = new ArrayList<>();
    protected final ArrayList<AbstractSkill> buffSpells = new ArrayList<>();

    protected float minSpellQuality = .1f;
    protected float maxSpellQuality = .3f;

    public WizardSupportGoal(T abstractSpellCastingMob, double pSpeedModifier, int pAttackInterval) {
        this(abstractSpellCastingMob, pSpeedModifier, pAttackInterval, pAttackInterval);
    }

    public WizardSupportGoal(T abstractSpellCastingMob, double pSpeedModifier, int pAttackIntervalMin, int pAttackIntervalMax) {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Flag.TARGET));
        this.mob = abstractSpellCastingMob;
        this.speedModifier = pSpeedModifier;
        this.attackIntervalMin = pAttackIntervalMin;
        this.attackIntervalMax = pAttackIntervalMax;
        this.attackRadius = 20;
        this.attackRadiusSqr = attackRadius * attackRadius;
    }

    public WizardSupportGoal<T> setSpells(List<AbstractSkill> healingSpells, List<AbstractSkill> buffSpells) {
        this.healingSpells.clear();
        this.buffSpells.clear();

        this.healingSpells.addAll(healingSpells);
        this.buffSpells.addAll(buffSpells);

        return this;
    }

    public WizardSupportGoal<T> setSpellQuality(float minSpellQuality, float maxSpellQuality) {
        this.minSpellQuality = minSpellQuality;
        this.maxSpellQuality = maxSpellQuality;
        return this;
    }

    public WizardSupportGoal<T> setIsFlying() {
        isFlying = true;
        return this;
    }

    /**
     * Returns whether execution should begin. You can also read and cache any state necessary for execution in this
     * method as well.
     */
    public boolean canUse() {
        if (this.mob.isAggressive()) {
            return false;
        }
        LivingEntity livingentity = this.mob.getSupportTarget();
        if (livingentity != null && livingentity.isAlive() && Utils.shouldHealEntity(mob, livingentity) && livingentity.getHealth() < livingentity.getMaxHealth() * 0.9f) {
            this.target = livingentity;
            return true;
        } else {
            return false;
        }
    }

    /**
     * Returns whether an in-progress EntityAIBase should continue executing
     */
    public boolean canContinueToUse() {
        return this.canUse() || this.target.isAlive() && !this.mob.getNavigation().isDone();
    }

    /**
     * Reset the task's internal state. Called when this task is interrupted by another one
     */
    public void stop() {
        this.target = null;
        this.seeTime = 0;
        this.attackTime = -1;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /**
     * Keep ticking a continuous task that has already been started
     */
    public void tick() {
        if (target == null) {
            return;
        }

        double distanceSquared = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
        hasLineOfSight = this.mob.getSensing().hasLineOfSight(this.target);
        if (hasLineOfSight) {
            ++this.seeTime;
        } else {
            this.seeTime = 0;
        }

        doMovement(distanceSquared);

        handleAttackLogic(distanceSquared);

    }

    protected void handleAttackLogic(double distanceSquared) {
        if (--this.attackTime <= 0) {

            if (!SkillcastingData.get(mob).isCasting()) {
                mob.lookAt(target, 180, 180);
                doSpellAction();
            }

            resetAttackTimer(distanceSquared);
            //irons_spellbooks.LOGGER.debug("WizardAttackGoal.tick.2: attackTime.1: {}", attackTime);
        }
        if (SkillcastingData.get(mob).isCasting()) {
            var spellData = SkillcastingData.get(mob).getActiveCast();
            if (target.isDeadOrDying() || spellData.context().skill().value().shouldAIStopCasting(spellData.context(), mob, target)) {
                SkillcastingManager.cancelCast(CasterRef.entity(mob), CastEndReason.INTERRUPTED);
            }
        }
    }

    protected void resetAttackTimer(double distanceSquared) {
        float f = (float) Math.sqrt(distanceSquared) / this.attackRadius;
        this.attackTime = (int) (f * (float) (this.attackIntervalMax - this.attackIntervalMin) + (float) this.attackIntervalMin);
    }

    protected void doMovement(double distanceSquared) {
        float movementDebuff = SkillcastingData.get(mob).isCasting() ? .2f : 1f;
        double effectiveSpeed = movementDebuff * speedModifier;

        //move closer to target or strafe around
        if (distanceSquared < attackRadiusSqr && seeTime >= 5) {
            //irons_spellbooks.LOGGER.debug("WizardAttackGoal.tick.1: distanceSquared: {},attackRadiusSqr: {}, seeTime: {}, attackTime: {}", distanceSquared, attackRadiusSqr, seeTime, attackTime);
            this.mob.getNavigation().stop();
            mob.lookAt(target, 30, 30);
        } else {
            if (isFlying)
                this.mob.getMoveControl().setWantedPosition(target.getX(), target.getY() + 2, target.getZ(), speedModifier);
            else
                this.mob.getNavigation().moveTo(this.target, effectiveSpeed);
        }
    }

    protected void doSpellAction() {
        var abstractSpell = getNextSpellType();
        if (abstractSpell == null) {
            return;
        }
        int spellLevel = (int) (abstractSpell.getMaxLevel() * Mth.lerp(mob.getRandom().nextFloat(), minSpellQuality, maxSpellQuality));
        spellLevel = Math.max(spellLevel, 1);
        SkillcastingUtils.initiateMobCast(mob, SkillRegistry.holder(abstractSpell), spellLevel, castContext -> {
            castContext.set(SkillcastingComponentTypes.TARGETED_ENTITIES, new TargetedEntitiesData(target));
            castContext.set(SkillcastingComponentTypes.DIRECTION_RESOLVER, new MobAimDirectionResolver(target));
        });
        mob.setSupportTarget(null);
    }

    protected @Nullable AbstractSkill getNextSpellType() {
        float shouldBuff = 0;
        if (!buffSpells.isEmpty() && target instanceof Mob mob && mob.isAggressive()) {
            shouldBuff = target.getHealth() / target.getMaxHealth();
        }
        return getSpell(mob.getRandom().nextFloat() > shouldBuff ? healingSpells : buffSpells);
    }

    protected @Nullable AbstractSkill getSpell(List<AbstractSkill> spells) {
        if (spells.isEmpty()) {
            return null;
        }
        return spells.get(mob.getRandom().nextInt(spells.size()));
    }

    @Override
    public void start() {
        resetAttackTimer(100);
        super.start();
    }
}