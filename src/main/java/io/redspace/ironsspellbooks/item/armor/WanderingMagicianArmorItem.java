package io.redspace.ironsspellbooks.item.armor;
import net.minecraft.world.item.equipment.ArmorType;

import io.redspace.ironsspellbooks.entity.armor.GenericCustomArmorRenderer;
import io.redspace.ironsspellbooks.entity.armor.WanderingMagicianModel;
import io.redspace.ironsspellbooks.registries.ArmorMaterialRegistry;
import com.geckolib.renderer.GeoArmorRenderer;

public class WanderingMagicianArmorItem extends ExtendedArmorItem {
    public WanderingMagicianArmorItem(ArmorType slot, Properties settings) {
        super(ArmorMaterialRegistry.WANDERING_MAGICIAN, slot, settings, withManaAttribute(25));
    }

    @Override
    public GeoArmorRenderer<?, ?> supplyRenderer() {
        return new GenericCustomArmorRenderer<>(new WanderingMagicianModel());
    }
}