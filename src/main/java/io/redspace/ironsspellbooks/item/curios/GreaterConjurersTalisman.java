package io.redspace.ironsspellbooks.item.curios;

import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.skillcasting.api.event.SkillRecastEvent;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.recast.RecastResult;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber
public class GreaterConjurersTalisman extends SimpleDescriptiveCurio {
    public GreaterConjurersTalisman(Properties properties) {
        super(properties);
    }

    @SubscribeEvent
    public static void skipSummonRecastCooldown(SkillRecastEvent.Finish event) {
        CastContext castContext = event.getCastContext();
        if (event.getRecastResult() == RecastResult.TIMEOUT
                && castContext.has(SkillcastingComponentTypes.SUMMONED_ENTITY_DATA)
                && castContext.entityOwner() instanceof LivingEntity owner
                && ItemRegistry.GREATER_CONJURERS_TALISMAN.get().isEquippedBy(owner)) {
            castContext.set(SkillcastingComponentTypes.IGNORE_COOLDOWN, Unit.INSTANCE);
        }
    }
}
