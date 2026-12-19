package io.redspace.ironsspellbooks.item.curios;

import io.redspace.ironsspellbooks.api.item.curios.AffinityData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.List;
import java.util.function.Consumer;

public class AffinityRing extends CurioBaseItem {

    public AffinityRing(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag pIsAdvanced) {
        var affinity = AffinityData.getAffinityData(pStack);
        if (affinity != AffinityData.NONE && !affinity.affinityData().isEmpty()) {
            tooltip.accept(Component.empty());
            tooltip.accept(Component.translatable("curios.modifiers.ring").withStyle(ChatFormatting.GOLD));
            affinity.getDescriptionComponent().forEach(tooltip);
        } else {
            tooltip.accept(Component.translatable("tooltip.irons_spellbooks.empty_affinity_ring").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }

    @Override
    public Component getName(ItemStack pStack) {
        return Component.translatable(this.getDescriptionId(), AffinityData.getAffinityData(pStack).getNameForItem());
    }

    public static class ClientExtension implements IClientItemExtensions {
    }
}