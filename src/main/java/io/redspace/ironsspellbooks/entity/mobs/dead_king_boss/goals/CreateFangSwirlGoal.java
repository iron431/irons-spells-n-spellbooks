package io.redspace.ironsspellbooks.entity.mobs.dead_king_boss.goals;

import io.redspace.skillcasting.util.SkillcastingUtils;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.entity.mobs.dead_king_boss.DeadKingBoss;
import io.redspace.skillcasting.data.component.TargetedEntitiesData;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.registry.SkillcastingAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

public class CreateFangSwirlGoal extends Goal {
    final DeadKingBoss mob;
    int cooldown;

    public CreateFangSwirlGoal(DeadKingBoss mob) {
        this.mob = mob;
        cooldown = 20 * 10;
    }

    @Override
    public boolean canUse() {
        // only use in ominous mode combat
        if (!(mob.isAggressive() && mob.isOminous()) || mob.isCasting()) {
            return false;
        }
        // cooldown
        return --cooldown <= 0;
    }

    @Override
    public void start() {
        Level level = mob.level;
        Entity target = mob.getTarget();
        cooldown = 20 * 10;
        if (target == null) {
            return;
        }
        SkillcastingUtils.initiateMobCast(mob, SpellRegistry.FANG_SWIRL_SPELL, (int) (8 * mob.getAttributeValue(SkillcastingAttributes.SUMMON_DAMAGE)),
                castContext -> castContext.set(SkillcastingComponentTypes.TARGETED_ENTITIES, new TargetedEntitiesData(target)));
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }
}
