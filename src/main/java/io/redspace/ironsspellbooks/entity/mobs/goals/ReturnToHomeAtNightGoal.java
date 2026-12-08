package io.redspace.ironsspellbooks.entity.mobs.goals;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ReturnToHomeAtNightGoal<T extends PathfinderMob & HomeOwner> extends WaterAvoidingRandomStrollGoal {

    T homeOwnerMob;

    public ReturnToHomeAtNightGoal(T pMob, double pSpeedModifier) {
        super(pMob, pSpeedModifier);
        this.homeOwnerMob = pMob;
    }

    @Override
    public boolean canUse() {
        return homeOwnerMob.getHome() != null && !mob.level.isDay() && super.canUse();
    }

    @Nullable
    @Override
    protected Vec3 getPosition() {
        BlockPos home = homeOwnerMob.getHome();
        if (home == null) {
            return super.getPosition();
        }
        if (mob.level.getChunkSource().getChunkNow(home.getX() >> 4, home.getZ() >> 4) == null) {
            return null;
        }
        return Vec3.atBottomCenterOf(home);
    }
}