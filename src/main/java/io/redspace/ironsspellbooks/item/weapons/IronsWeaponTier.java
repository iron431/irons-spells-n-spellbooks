package io.redspace.ironsspellbooks.item.weapons;

public interface IronsWeaponTier {
    default net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() { return net.minecraft.tags.BlockTags.INCORRECT_FOR_WOODEN_TOOL; }
    default net.minecraft.world.item.crafting.Ingredient getRepairIngredient() { return net.minecraft.world.item.crafting.Ingredient.of(net.minecraft.world.item.Items.AIR); }
    float getAttackDamageBonus();
    float getSpeed();
    AttributeContainer[] getAdditionalAttributes();
    default int getUses() { return 0; }
    default int getEnchantmentValue() { return 0; }
}