package io.redspace.ironsspellbooks.registries;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public class ArmorMaterialRegistry {
    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(ResourceKey.createRegistryKey(IronsSpellbooks.id("armor_material")), IronsSpellbooks.MODID);

    public static void register(IEventBus eventBus) { ARMOR_MATERIALS.register(eventBus); }

    public static Holder<ArmorMaterial> TARNISHED = register("tarnished", makeArmorMap(0, 0, 0, 0), 15, SoundEvents.ARMOR_EQUIP_DIAMOND, Tags.Items.INGOTS_IRON, 0, 0);
    public static Holder<ArmorMaterial> WANDERING_MAGICIAN = register("wandering_magician", makeArmorMap(2, 6, 5, 2), 15, SoundEvents.ARMOR_EQUIP_LEATHER, Tags.Items.LEATHERS, 0, 0);
    public static Holder<ArmorMaterial> PUMPKIN = register("pumpkin", schoolArmorMap(), 15, SoundEvents.ARMOR_EQUIP_TURTLE, ItemTags.REPAIRS_LEATHER_ARMOR, 0, 0);
    public static Holder<ArmorMaterial> SCHOOL = register("school_armor", schoolArmorMap(), 20, SoundEvents.ARMOR_EQUIP_LEATHER, ItemTags.REPAIRS_LEATHER_ARMOR, 0, 0);
    public static Holder<ArmorMaterial> NETHERITE_BATTLEMAGE = register("netherite_battlemage", schoolArmorMap(), 20, SoundEvents.ARMOR_EQUIP_NETHERITE, Tags.Items.INGOTS_NETHERITE, 3, 0);
    public static Holder<ArmorMaterial> PALADIN = register("paladin", schoolArmorMap(), 40, SoundEvents.ARMOR_EQUIP_NETHERITE, ModTags.MITHRIL_INGOT, 4, 0.4f);
    public static Holder<ArmorMaterial> INFERNAL_SORCERER = register("infernal_sorcerer", schoolArmorMap(), 40, SoundEvents.ARMOR_EQUIP_NETHERITE, ModTags.MITHRIL_INGOT, 0, 0f);
    public static Holder<ArmorMaterial> BOOTS_OF_SPEED = register("speed_boots", schoolArmorMap(), 40, SoundEvents.ARMOR_EQUIP_LEATHER, ModTags.MITHRIL_INGOT, 0, 0f);
    public static Holder<ArmorMaterial> DEV = register("dev", makeArmorMap(20, 20, 20, 20), 20, SoundEvents.ARMOR_EQUIP_GOLD, Tags.Items.INGOTS_GOLD, 20, 20);

    private static Holder<ArmorMaterial> register(String name, Map<ArmorType, Integer> defense, int enchantmentValue,
            Holder<SoundEvent> equipSound, TagKey<Item> repairIngredient, float toughness, float knockbackResistance) {
        ResourceKey<EquipmentAsset> assetId = ResourceKey.create(EquipmentAssets.ROOT_ID, IronsSpellbooks.id(name));
        return Holder.direct(new ArmorMaterial(15, defense, enchantmentValue, equipSound, toughness, knockbackResistance, repairIngredient, assetId));
    }

    public static EnumMap<ArmorType, Integer> makeArmorMap(int helmet, int chestplate, int leggings, int boots) {
        EnumMap<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        map.put(ArmorType.BOOTS, boots);
        map.put(ArmorType.LEGGINGS, leggings);
        map.put(ArmorType.CHESTPLATE, chestplate);
        map.put(ArmorType.HELMET, helmet);
        return map;
    }

    public static EnumMap<ArmorType, Integer> schoolArmorMap() { return makeArmorMap(3, 8, 6, 3); }
}