package io.redspace.ironsspellbooks.item.armor;
import net.minecraft.world.item.equipment.ArmorType;

import io.redspace.ironsspellbooks.api.spells.IPresetSpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;

import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

public abstract class ImbuableChestplateArmorItem extends ExtendedArmorItem implements IPresetSpellContainer {

    public ImbuableChestplateArmorItem(Holder<ArmorMaterial> pMaterial, ArmorType pType, Properties pProperties, AttributeContainer... attributes) {
        super(pMaterial, pType, pProperties, attributes);
    }

    @Override
    public void initializeSpellContainer(ItemStack itemStack) {
        if (itemStack == null) {
            return;
        }

        if (itemStack.has(DataComponents.EQUIPPABLE) && itemStack.get(DataComponents.EQUIPPABLE).slot() == net.minecraft.world.entity.EquipmentSlot.CHEST) {
            if (!ISpellContainer.isSpellContainer(itemStack)) {
                var spellContainer = ISpellContainer.create(1, true, true);
                ISpellContainer.set(itemStack, spellContainer);
            }
        }
    }
}
