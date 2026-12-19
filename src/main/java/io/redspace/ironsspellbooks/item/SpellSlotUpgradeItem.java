package io.redspace.ironsspellbooks.item;

import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;
import java.util.function.Consumer;

public class SpellSlotUpgradeItem extends Item {
    private final int maxSlots;
    private final Component description;

    @Deprecated
    public SpellSlotUpgradeItem(int maxSlotsToUpgradeTo) {
        this(maxSlotsToUpgradeTo, ItemPropertiesHelper.material().rarity(Rarity.RARE));
    }

    public SpellSlotUpgradeItem(int maxSlotsToUpgradeTo, Item.Properties properties) {
        super(properties);
        this.maxSlots = maxSlotsToUpgradeTo;
        this.description = Component.translatable("item.irons_spellbooks.spell_slot_upgrade_desc", maxSlotsToUpgradeTo).withStyle(ChatFormatting.GRAY);
    }

    public int maxSlots() {
        return maxSlots;
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, context, display, tooltip, pIsAdvanced);
        tooltip.accept(description);
    }
}
