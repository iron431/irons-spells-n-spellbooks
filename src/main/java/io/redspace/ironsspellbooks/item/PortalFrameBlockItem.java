package io.redspace.ironsspellbooks.item;

import net.minecraft.world.item.component.TooltipDisplay;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

import java.util.List;
import java.util.function.Consumer;

public class PortalFrameBlockItem extends BlockItem {
    private static final Component DESCRIPTION = Component.translatable("block.irons_spellbooks.portal_frame.desc").withStyle(ChatFormatting.GRAY);

    public PortalFrameBlockItem(Item.Properties properties) {
        super(BlockRegistry.PORTAL_FRAME.get(), properties);
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext pContext, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag pTooltipFlag) {
        super.appendHoverText(pStack, pContext, display, tooltip, pTooltipFlag);
        tooltip.accept(DESCRIPTION);
    }
}
