package io.redspace.ironsspellbooks.item;

import io.redspace.ironsspellbooks.item.spell_containers.ScrollContainer;
import io.redspace.ironsspellbooks.spells.SpellCastSources;
import io.redspace.ironsspellbooks.spells.SpellcastingComponentTypes;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.cast.BlockCasterRef;
import io.redspace.skillcasting.data.cast.CastEndReason;
import io.redspace.skillcasting.data.cast.CastSource;
import io.redspace.skillcasting.data.cast.CastType;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.skill.SkillData;
import io.redspace.skillcasting.event.SkillCastEvent;
import io.redspace.skillcasting.lifecycle.SkillcastingManager;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.util.Unit;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber
public class ScrollDispenseBehavior extends OptionalDispenseItemBehavior {
    @Override
    protected ItemStack execute(BlockSource blockSource, ItemStack stack) {
        setSuccess(false);
        SkillData scrollData = ScrollContainer.getScrollData(stack);
        if (scrollData == null) {
            return stack;
        }
        CasterRef caster = CasterRef.block(blockSource.blockEntity());
        CastContext context = SkillcastingManager.buildCastContext(caster, scrollData.getHolder(), scrollData.getLevel(), CastSource.of(SpellCastSources.DISPENSER, ""));
        context.set(SkillcastingComponentTypes.IGNORE_COOLDOWN, Unit.INSTANCE);
        if (SkillcastingManager.initiateCast(caster, context)) {
            setSuccess(true);
            context.set(SpellcastingComponentTypes.SCROLL_STACK, stack.split(1));
        }
        return stack;
    }

    @SubscribeEvent
    public static void returnUncastScroll(SkillCastEvent.Complete event) {
        CastContext context = event.getCastContext();
        boolean hasCast = event.getCastEndReason() == CastEndReason.COMPLETED || context.skill().value().getCastType() == CastType.CONTINUOUS;
        if (hasCast || !(context.caster() instanceof BlockCasterRef block) || !(block.blockEntity() instanceof DispenserBlockEntity dispenser)) {
            return;
        }
        ItemStack scroll = context.getOrDefault(SpellcastingComponentTypes.SCROLL_STACK, ItemStack.EMPTY);
        if (!dispenser.isRemoved()) {
            scroll = dispenser.insertItem(scroll);
            dispenser.setChanged();
        }
        BlockPos pos = dispenser.getBlockPos();
        Containers.dropItemStack(context.level(), pos.getX(), pos.getY(), pos.getZ(), scroll);
    }
}
