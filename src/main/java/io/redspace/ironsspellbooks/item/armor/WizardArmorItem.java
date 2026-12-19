package io.redspace.ironsspellbooks.item.armor;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.armor.DyeableArmorRenderer;
import io.redspace.ironsspellbooks.entity.armor.GenericArmorModel;
import io.redspace.ironsspellbooks.registries.ArmorMaterialRegistry;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import com.geckolib.renderer.GeoArmorRenderer;

import java.util.Map;

public class WizardArmorItem extends ImbuableChestplateArmorItem implements IDisableJacket {
    private static final String descIdHat = "item.irons_spellbooks.wizard_helmet.hat";
    private static final String descIdHood = "item.irons_spellbooks.wizard_helmet.hood";

    public WizardArmorItem(ArmorType type, Properties settings) {
        super(ArmorMaterialRegistry.SCHOOL, type, settings, withManaAndSpellPowerAttribute(125, 0.05));
    }

    @Override
    public @NotNull Component getName(ItemStack stack) {
        var equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot() != net.minecraft.world.entity.EquipmentSlot.HEAD) {
            return super.getName(stack);
        }
        String variant = stack.get(ComponentRegistry.CLOTHING_VARIANT);
        return Component.translatable("hat".equals(variant) ? descIdHat : descIdHood);
    }

    @Override
    public GeoArmorRenderer<?, ?> supplyRenderer() {
        return new DyeableArmorRenderer<>(new GenericArmorModel<WizardArmorItem>("wizard")
                .variants(Map.of("hat", IronsSpellbooks.id("geo/wizard_armor_hat"))));
    }
}
