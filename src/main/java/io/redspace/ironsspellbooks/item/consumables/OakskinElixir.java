package io.redspace.ironsspellbooks.item.consumables;

import io.redspace.ironsspellbooks.effect.CustomDescriptionMobEffect;
import io.redspace.ironsspellbooks.effect.OakskinData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class OakskinElixir extends DrinkableItem {
    private final Supplier<MobEffectInstance> potionEffect;

    boolean foilOverride;

    public OakskinElixir(Properties pProperties, Supplier<MobEffectInstance> potionEffect) {
        super(pProperties, OakskinElixir::applyEffect, Items.GLASS_BOTTLE, true);
        this.potionEffect = potionEffect;
    }

    public OakskinElixir(Properties pProperties, Supplier<MobEffectInstance> potionEffect, boolean foil) {
        this(pProperties, potionEffect);
        this.foilOverride = foil;
    }

    public MobEffectInstance getMobEffect() {
        return this.potionEffect.get();
    }

    private static void applyEffect(ItemStack itemStack, LivingEntity livingEntity) {
        if (itemStack.getItem() instanceof OakskinElixir elixir && elixir.potionEffect.get() != null) {
            livingEntity.addEffect(elixir.potionEffect.get());
            OakskinData.setFromElixir(livingEntity);
        }
    }

    @Override
    public boolean isFoil(ItemStack pStack) {
        return super.isFoil(pStack) || foilOverride;
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag pIsAdvanced) {
        List<Component> tooltipLines = new java.util.ArrayList<>();
        Iterable<MobEffectInstance> iterable = List.of(this.getMobEffect());
        PotionContents.addPotionTooltip(iterable, tooltipLines::add, 1f, context.tickRate());
        if (this.potionEffect.get().getEffect().value() instanceof CustomDescriptionMobEffect customDescriptionMobEffect) {
            CustomDescriptionMobEffect.handleCustomPotionTooltip(pStack, tooltipLines, false, this.potionEffect.get(), customDescriptionMobEffect);
            tooltipLines.forEach(tooltip);
        }
    }
//
//    @Override
//    public int getMaxStackSize(ItemStack stack) {
//        return Items.POTION.getMaxStackSize();
//    }

}
