package io.redspace.ironsspellbooks.item.armor;
import net.minecraft.world.item.equipment.ArmorType;


import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.entity.armor.ArchevokerArmorModel;
import io.redspace.ironsspellbooks.entity.armor.GenericCustomArmorRenderer;
import io.redspace.ironsspellbooks.registries.ArmorMaterialRegistry;
import com.geckolib.renderer.GeoArmorRenderer;

public class ArchevokerArmorItem extends ImbuableChestplateArmorItem {
    public ArchevokerArmorItem(ArmorType type, Properties settings) {
        super(ArmorMaterialRegistry.SCHOOL, type, settings, schoolAttributes(AttributeRegistry.EVOCATION_SPELL_POWER));
    }

    @Override
    public GeoArmorRenderer<?, ?> supplyRenderer() {
        return new GenericCustomArmorRenderer<>(new ArchevokerArmorModel());
    }
}
