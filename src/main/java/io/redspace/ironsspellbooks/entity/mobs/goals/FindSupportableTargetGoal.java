package io.redspace.ironsspellbooks.entity.mobs.goals;

import io.redspace.ironsspellbooks.entity.mobs.SupportMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.EnumSet;

public class FindSupportableTargetGoal<M extends Mob & SupportMob> extends TargetGoal {
    protected LivingEntity target;
    private final SupportMob supportMob;
    private final Class<? extends LivingEntity> targetType;
    private final TargetingConditions supportConditions;
    private final int randomInterval = 40;

    public FindSupportableTargetGoal(M mob, Class<? extends LivingEntity> targetType, boolean mustSee, TargetingConditions.Selector predicate) {
        super(mob, mustSee, false);
        this.supportMob = mob;
        this.targetType = targetType;
        this.supportConditions = TargetingConditions.forNonCombat()
                .range(this.getFollowDistance() * 2)
                .selector(predicate);
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (this.randomInterval > 0 && this.mob.getRandom().nextInt(this.randomInterval) != 0) {
            return false;
        }
        if (!(this.mob.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        double range = this.getFollowDistance() * 2;
        AABB searchArea = this.mob.getBoundingBox().inflate(range, 4.0D, range);
        this.target = this.mob.level().getEntitiesOfClass(this.targetType, searchArea,
                        candidate -> this.supportConditions.test(serverLevel, this.mob, candidate))
                .stream()
                .min(Comparator.comparingDouble(this.mob::distanceToSqr))
                .orElse(null);
        return this.target != null;
    }

    @Override
    public void start() {
        super.start();
        this.supportMob.setSupportTarget(this.target);
        this.mob.setTarget(null);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity supportTarget = this.supportMob.getSupportTarget();
        return supportTarget != null && (this.mob.tickCount % 20 != 0
                || this.mob.level() instanceof ServerLevel serverLevel
                && this.supportConditions.test(serverLevel, this.mob, supportTarget));
    }

    @Override
    public void stop() {
        this.supportMob.setSupportTarget(null);
        this.target = null;
    }
}