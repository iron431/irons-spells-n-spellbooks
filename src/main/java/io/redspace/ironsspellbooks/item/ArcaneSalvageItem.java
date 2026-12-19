package io.redspace.ironsspellbooks.item;

import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;
import java.util.function.Consumer;

public class ArcaneSalvageItem extends Item {
    private static final Component description = Component.translatable("item.irons_spellbooks.arcane_salvage_desc").withStyle(ChatFormatting.GRAY);

    public ArcaneSalvageItem() {
        super(ItemPropertiesHelper.material());
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, context, display, tooltip, pIsAdvanced);
        tooltip.accept(description);
    }
}
