package io.redspace.ironsspellbooks.item.armor;
import net.minecraft.world.item.equipment.ArmorType;

import io.redspace.ironsspellbooks.entity.armor.pumpkin.PumpkinArmorModel;
import io.redspace.ironsspellbooks.entity.armor.pumpkin.PumpkinArmorRenderer;
import io.redspace.ironsspellbooks.registries.ArmorMaterialRegistry;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.geckolib.renderer.GeoArmorRenderer;

public class PumpkinArmorItem extends ExtendedArmorItem {
    public PumpkinArmorItem(ArmorType slot, Properties settings) {
        super(ArmorMaterialRegistry.PUMPKIN, slot, settings, withManaAttribute(75));
    }

    public boolean isEnderMask(ItemStack stack, Player player, Enderman endermanEntity) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(this);
    }

    @Override
    public GeoArmorRenderer<?, ?> supplyRenderer() {
        return new PumpkinArmorRenderer(new PumpkinArmorModel());
    }
}
