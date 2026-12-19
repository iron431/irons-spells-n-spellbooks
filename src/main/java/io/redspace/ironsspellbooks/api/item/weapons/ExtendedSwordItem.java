package io.redspace.ironsspellbooks.api.item.weapons;

import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;

public class ExtendedSwordItem extends Item {
    public ExtendedSwordItem(IronsWeaponTier tier, Properties properties) {
        super(createProperties(tier, properties));
    }

    private static Properties createProperties(IronsWeaponTier tier, Properties properties) {
        Properties result = properties
                .attributes(createAttributes(tier))
                .component(DataComponents.WEAPON, new Weapon(1));
        if (tier.getUses() > 0) {
            result = result.durability(tier.getUses());
        }
        if (tier.getEnchantmentValue() > 0) {
            result = result.enchantable(tier.getEnchantmentValue());
        }
        return result;
    }

    public static ItemAttributeModifiers createAttributes(IronsWeaponTier tier) {
        var builder = ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, tier.getAttackDamageBonus(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, tier.getSpeed(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                );
        for (AttributeContainer holder : tier.getAdditionalAttributes()) {
            builder.add(holder.attribute(), holder.createModifier(EquipmentSlot.MAINHAND.getName()), EquipmentSlotGroup.MAINHAND);
        }
        return builder.build();
    }
}