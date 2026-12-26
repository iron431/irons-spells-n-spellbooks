package io.redspace.ironsspellbooks.util;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.material.Fluid;

public class ModTags {
    public static final TagKey<Item> SCHOOL_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "school_focus"));
    public static final TagKey<Item> FIRE_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "fire_focus"));
    public static final TagKey<Item> ICE_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "ice_focus"));
    public static final TagKey<Item> LIGHTNING_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "lightning_focus"));
    public static final TagKey<Item> ENDER_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "ender_focus"));
    public static final TagKey<Item> HOLY_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "holy_focus"));
    public static final TagKey<Item> BLOOD_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "blood_focus"));
    public static final TagKey<Item> EVOCATION_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "evocation_focus"));
    public static final TagKey<Item> ELDRITCH_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "eldritch_focus"));
    public static final TagKey<Item> NATURE_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "nature_focus"));
    public static final TagKey<Item> INSCRIBED_RUNES = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "inscribed_rune"));
    public static final TagKey<Item> MITHRIL_INGOT = ItemTags.create(ResourceLocation.parse("forge:ingots/mithril"));
    public static final TagKey<Item> CAN_BE_UPGRADED = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "upgrade_whitelist"));
    public static final TagKey<Item> CAN_BE_IMBUED = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "imbue_whitelist"));
    public static final TagKey<Item> BASE_WIZARD_HELMET = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "wizard_base_helmet"));
    public static final TagKey<Item> BASE_WIZARD_CHESTPLATE = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "wizard_base_chestplate"));
    public static final TagKey<Item> BASE_WIZARD_LEGGINGS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "wizard_base_leggings"));
    public static final TagKey<Item> BASE_WIZARD_BOOTS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "wizard_base_boots"));
    public static final TagKey<Item> DEAD_KING_RESPAWNABLE = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "dead_king_respawnable"));
    public static final TagKey<Item> SPELLBOOK_CURIO = ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "spellbook"));
    public static final TagKey<Item> ADD_TO_LECTERN_AND_BOOKSHELF = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "add_to_lectern_and_bookshelf"));
    public static final TagKey<Item> ARCANE_INGOT_BASE = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "arcane_ingot_base"));
    public static final TagKey<Item> ARMOR_BOOTS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "armors/boots"));
    public static final TagKey<Item> ARMOR_CHESTPLATES = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "armors/chestplates"));
    public static final TagKey<Item> ARMOR_HELMETS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "armors/helmets"));
    public static final TagKey<Item> ARMOR_LEGGINGS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "armors/leggings"));
    public static final TagKey<Item> LOOTABLE_FOCUS = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "lootable_focus"));
    public static final TagKey<Item> MITHRIL_MATERIAL = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "mithril_material"));
    public static final TagKey<Item> PATCHOULI_DROP = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "patchouli_drop"));
    public static final TagKey<Item> STAFF = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "staff"));
    public static final TagKey<Item> TWILIGHT_GALE_CRYSTAL = ItemTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "twilight_gale_crystal"));
    public static final TagKey<Item> CURIO_NECKLACE = ItemTags.create(ResourceLocation.parse("curios:necklace"));
    public static final TagKey<Item> CURIO_RING = ItemTags.create(ResourceLocation.parse("curios:ring"));
    public static final TagKey<Item> INGOTS_PYRIUM = ItemTags.create(ResourceLocation.parse("forge:ingots/pyrium"));
    public static final TagKey<Item> RAW_MATERIALS_MITHRIL = ItemTags.create(ResourceLocation.parse("forge:raw_materials/mithril"));
    public static final TagKey<Item> ORES_MITHRIL_ITEM = ItemTags.create(ResourceLocation.parse("forge:ores/mithril"));
    public static final TagKey<Block> SPECTRAL_HAMMER_MINEABLE = BlockTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "spectral_hammer_mineable"));
    public static final TagKey<Block> GUARDED_BY_WIZARDS = BlockTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "guarded_by_wizards"));
    public static final TagKey<Block> PREVENT_POCKET_DIMENSION_PLACEMENT = BlockTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "pocket_dimension_prevent_placement"));
    public static final TagKey<Block> CITADEL_CAN_DECAY = BlockTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "citadel_can_decay"));
    public static final TagKey<Block> ICE_SPIDER_DEN_REPLACEABLE = BlockTags.create(ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "ice_spider_den_replaceable"));
    public static final TagKey<Block> ORES_MITHRIL_BLOCK = BlockTags.create(ResourceLocation.parse("forge:ores/mithril"));

    public static final TagKey<MobEffect> CLEANSE_IMMUNE = TagKey.create(Registries.MOB_EFFECT, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "cleanse_immune"));
    public static final TagKey<MobEffect> AFFECTED_BY_SPIDER_ASPECT = TagKey.create(Registries.MOB_EFFECT, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "affected_by_spider_aspect"));

    public static final TagKey<Structure> WAYWARD_COMPASS_LOCATOR = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "wayward_compass_locator"));

    public static final TagKey<EntityType<?>> ALWAYS_HEAL = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "always_heal"));
    public static final TagKey<EntityType<?>> CANT_ROOT = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "cant_root"));
    public static final TagKey<EntityType<?>> VILLAGE_ALLIES = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "village_allies"));
    public static final TagKey<EntityType<?>> CANT_USE_PORTAL = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "cant_use_portal"));
    public static final TagKey<EntityType<?>> INFERNAL_ALLIES = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "infernal_allies"));
    public static final TagKey<EntityType<?>> GUIDING_BOLT_IMMUNE = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "guiding_bolt_immune"));
    public static final TagKey<EntityType<?>> CANT_PRODUCE_BLOOD = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "cant_produce_blood"));
    public static final TagKey<EntityType<?>> CANT_PARRY = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "cant_parry"));
    public static final TagKey<EntityType<?>> CANT_RICOCHET = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "cant_ricochet"));
    public static final TagKey<EntityType<?>> SUMMONS = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "summons"));

    public static final TagKey<Biome> ICE_SPIDER_PATROLS = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "ice_spider_patrols"));
    public static final TagKey<Biome> HAS_STRUCTURE_CATACOMBS = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "has_structure/catacombs"));
    public static final TagKey<Biome> HAS_STRUCTURE_EVOKER_FORT = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "has_structure/evoker_fort"));
    public static final TagKey<Biome> HAS_STRUCTURE_ICE_SPIDER_DEN = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "has_structure/ice_spider_den"));
    public static final TagKey<Biome> HAS_STRUCTURE_IMPALED_ICEBREAKER = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "has_structure/impaled_icebreaker"));
    public static final TagKey<Biome> HAS_STRUCTURE_MANGROVE_HUT = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "has_structure/mangrove_hut"));
    public static final TagKey<Biome> HAS_STRUCTURE_MOUNTAIN_TOWER = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "has_structure/mountain_tower"));
    public static final TagKey<Biome> HAS_STRUCTURE_PYROMANCER_TOWER = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "has_structure/pyromancer_tower"));

    public static final TagKey<Biome> NO_DEFAULT_MONSTERS = TagKey.create(Registries.BIOME, ResourceLocation.parse("forge:no_default_monsters"));

    public static final TagKey<Fluid> CAULDRON_FLUID_DISALLOW = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "alchemist_cauldron_disallow"));

    public static final TagKey<Instrument> FOG_HORN = TagKey.create(Registries.INSTRUMENT, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "fog_horn"));

    private static TagKey<DamageType> create(String tag) {
        return TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, tag));
    }
}
