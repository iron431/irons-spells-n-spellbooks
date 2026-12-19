package io.redspace.ironsspellbooks.item;
import net.minecraft.world.InteractionResult;

import io.redspace.ironsspellbooks.network.OpenEldritchScreenPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.function.Consumer;

public class EldritchManuscript extends Item {
    private static final Component description = Component.translatable("item.irons_spellbooks.eldritch_manuscript_desc").withStyle(ChatFormatting.GRAY);

    public EldritchManuscript(Item.Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand pUsedHand) {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new OpenEldritchScreenPacket(pUsedHand));
        }
        return super.use(level, player, pUsedHand);
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext pContext, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pContext, display, tooltip, pIsAdvanced);
        tooltip.accept(description);
    }
}
