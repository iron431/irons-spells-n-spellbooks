package io.redspace.ironsspellbooks.datagen.tags;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class IronItemTagsProvider extends ItemTagsProvider {
    public IronItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, IronsSpellbooks.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        copy(Tags.Blocks.BOOKSHELVES, Tags.Items.BOOKSHELVES);
        copy(Tags.Blocks.ORES, Tags.Items.ORES);
        copy(ModTags.ORES_MITHRIL_BLOCK, ModTags.ORES_MITHRIL_ITEM);
        copy(Tags.Blocks.ORES_IN_GROUND_STONE, Tags.Items.ORES_IN_GROUND_STONE);
        copy(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE, Tags.Items.ORES_IN_GROUND_DEEPSLATE);

        tag(ModTags.ADD_TO_LECTERN_AND_BOOKSHELF)
            .add(
                ItemRegistry.UNTRANSLATED_ARCHEVOKER_LOGBOOK.get(),
                ItemRegistry.TRANSLATED_ARCHEVOKER_LOGBOOK.get(),
                ItemRegistry.RUINED_BOOK.get(),
                ItemRegistry.UNCHAINED_BOOK.get(),
                ItemRegistry.THE_CHRONICLE.get()
            )
            .addTag(ModTags.SPELLBOOK_CURIO);

        tag(ModTags.ARCANE_INGOT_BASE)
            .addTag(Tags.Items.INGOTS_IRON)
            .addTag(Tags.Items.INGOTS_COPPER)
            .addTag(Tags.Items.INGOTS_GOLD);

        tag(ModTags.BLOOD_FOCUS)
            .add(ItemRegistry.BLOOD_VIAL.get());

        tag(ModTags.DEAD_KING_RESPAWNABLE)
            .add(ItemRegistry.DEAD_KING_PHYLACTERY.get());

        tag(ModTags.ELDRITCH_FOCUS)
            .add(Items.ECHO_SHARD);

        tag(ModTags.ENDER_FOCUS)
            .add(Items.ENDER_PEARL);

        tag(ModTags.EVOCATION_FOCUS)
            .add(Items.EMERALD);

        tag(ModTags.FIRE_FOCUS)
            .add(Items.BLAZE_ROD);

        tag(ModTags.HOLY_FOCUS)
            .add(ItemRegistry.DIVINE_PEARL.get());

        tag(ModTags.ICE_FOCUS)
            .add(ItemRegistry.FROZEN_BONE_SHARD.get());

        tag(ModTags.INSCRIBED_RUNES)
            .add(
                ItemRegistry.FIRE_RUNE.get(),
                ItemRegistry.ICE_RUNE.get(),
                ItemRegistry.LIGHTNING_RUNE.get(),
                ItemRegistry.HOLY_RUNE.get(),
                ItemRegistry.ENDER_RUNE.get(),
                ItemRegistry.BLOOD_RUNE.get(),
                ItemRegistry.EVOCATION_RUNE.get(),
                ItemRegistry.NATURE_RUNE.get(),
                ItemRegistry.MANA_RUNE.get(),
                ItemRegistry.PROTECTION_RUNE.get(),
                ItemRegistry.COOLDOWN_RUNE.get()
            );

        tag(ModTags.LIGHTNING_FOCUS)
            .add(ItemRegistry.LIGHTNING_BOTTLE.get());

        tag(ModTags.LOOTABLE_FOCUS)
            .addTag(ModTags.SCHOOL_FOCUS)
            .remove(ModTags.ELDRITCH_FOCUS)
            .remove(Items.BLAZE_ROD);

        tag(ModTags.MITHRIL_MATERIAL)
            .addOptional(new ResourceLocation("irons_spellbooks", "mithril_ingot"))
            .addOptional(new ResourceLocation("irons_spellbooks", "arcane_salvage"));

        tag(ModTags.NATURE_FOCUS)
            .add(Items.POISONOUS_POTATO);

        tag(ModTags.PATCHOULI_DROP)
            .addOptional(new ResourceLocation("patchouli", "guide_book"));

        tag(ModTags.SCHOOL_FOCUS)
            .addTag(ModTags.FIRE_FOCUS)
            .addTag(ModTags.ICE_FOCUS)
            .addTag(ModTags.LIGHTNING_FOCUS)
            .addTag(ModTags.HOLY_FOCUS)
            .addTag(ModTags.ENDER_FOCUS)
            .addTag(ModTags.BLOOD_FOCUS)
            .addTag(ModTags.EVOCATION_FOCUS)
            .addTag(ModTags.NATURE_FOCUS)
            .addTag(ModTags.ELDRITCH_FOCUS);

        tag(ModTags.STAFF)
            .add(
                ItemRegistry.GRAYBEARD_STAFF.get(),
                ItemRegistry.ARTIFICER_STAFF.get(),
                ItemRegistry.ICE_STAFF.get(),
                ItemRegistry.LIGHTNING_ROD_STAFF.get(),
                ItemRegistry.BLOOD_STAFF.get(),
                ItemRegistry.PYRIUM_STAFF.get()
            );

        tag(ModTags.TWILIGHT_GALE_CRYSTAL)
            .add(Items.QUARTZ)
            .addOptional(new ResourceLocation("irons_jewelry", "moonstone"));

        tag(ModTags.BASE_WIZARD_BOOTS)
            .add(ItemRegistry.WIZARD_BOOTS.get());

        tag(ModTags.BASE_WIZARD_CHESTPLATE)
            .add(ItemRegistry.WIZARD_CHESTPLATE.get());

        tag(ModTags.BASE_WIZARD_HELMET)
            .add(
                ItemRegistry.WIZARD_HELMET.get(),
                ItemRegistry.WIZARD_HAT.get()
            );

        tag(ModTags.BASE_WIZARD_LEGGINGS)
            .add(ItemRegistry.WIZARD_LEGGINGS.get());

        tag(ModTags.ARMOR_BOOTS)
            .add(
                ItemRegistry.WANDERING_MAGICIAN_BOOTS.get(),
                ItemRegistry.PUMPKIN_BOOTS.get(),
                ItemRegistry.PYROMANCER_BOOTS.get(),
                ItemRegistry.ELECTROMANCER_BOOTS.get(),
                ItemRegistry.ARCHEVOKER_BOOTS.get(),
                ItemRegistry.CULTIST_BOOTS.get(),
                ItemRegistry.CRYOMANCER_BOOTS.get(),
                ItemRegistry.SHADOWWALKER_BOOTS.get(),
                ItemRegistry.PRIEST_BOOTS.get(),
                ItemRegistry.PLAGUED_BOOTS.get(),
                ItemRegistry.NETHERITE_MAGE_BOOTS.get(),
                ItemRegistry.BOOTS_OF_SPEED.get(),
                ItemRegistry.WIZARD_BOOTS.get()
            );

        tag(ModTags.ARMOR_CHESTPLATES)
            .add(
                ItemRegistry.WANDERING_MAGICIAN_CHESTPLATE.get(),
                ItemRegistry.PUMPKIN_CHESTPLATE.get(),
                ItemRegistry.PYROMANCER_CHESTPLATE.get(),
                ItemRegistry.ELECTROMANCER_CHESTPLATE.get(),
                ItemRegistry.ARCHEVOKER_CHESTPLATE.get(),
                ItemRegistry.CULTIST_CHESTPLATE.get(),
                ItemRegistry.CRYOMANCER_CHESTPLATE.get(),
                ItemRegistry.SHADOWWALKER_CHESTPLATE.get(),
                ItemRegistry.PRIEST_CHESTPLATE.get(),
                ItemRegistry.PLAGUED_CHESTPLATE.get(),
                ItemRegistry.NETHERITE_MAGE_CHESTPLATE.get(),
                ItemRegistry.PALADIN_CHESTPLATE.get(),
                ItemRegistry.WIZARD_CHESTPLATE.get(),
                ItemRegistry.INFERNAL_SORCERER_CHESTPLATE.get()
            );

        tag(ModTags.ARMOR_HELMETS)
            .add(
                ItemRegistry.TARNISHED_CROWN.get(),
                ItemRegistry.WANDERING_MAGICIAN_HELMET.get(),
                ItemRegistry.PUMPKIN_HELMET.get(),
                ItemRegistry.PYROMANCER_HELMET.get(),
                ItemRegistry.ELECTROMANCER_HELMET.get(),
                ItemRegistry.ARCHEVOKER_HELMET.get(),
                ItemRegistry.CULTIST_HELMET.get(),
                ItemRegistry.CRYOMANCER_HELMET.get(),
                ItemRegistry.SHADOWWALKER_HELMET.get(),
                ItemRegistry.PRIEST_HELMET.get(),
                ItemRegistry.PLAGUED_HELMET.get(),
                ItemRegistry.NETHERITE_MAGE_HELMET.get(),
                ItemRegistry.WIZARD_HELMET.get(),
                ItemRegistry.WIZARD_HAT.get()
            );

        tag(ModTags.ARMOR_LEGGINGS)
            .add(
                ItemRegistry.WANDERING_MAGICIAN_LEGGINGS.get(),
                ItemRegistry.PUMPKIN_LEGGINGS.get(),
                ItemRegistry.PYROMANCER_LEGGINGS.get(),
                ItemRegistry.ELECTROMANCER_LEGGINGS.get(),
                ItemRegistry.ARCHEVOKER_LEGGINGS.get(),
                ItemRegistry.CULTIST_LEGGINGS.get(),
                ItemRegistry.CRYOMANCER_LEGGINGS.get(),
                ItemRegistry.SHADOWWALKER_LEGGINGS.get(),
                ItemRegistry.PRIEST_LEGGINGS.get(),
                ItemRegistry.PLAGUED_LEGGINGS.get(),
                ItemRegistry.NETHERITE_MAGE_LEGGINGS.get(),
                ItemRegistry.WIZARD_LEGGINGS.get()
            );

        tag(ItemTags.BOOKSHELF_BOOKS)
            .add(
                ItemRegistry.CHAINED_BOOK.get(),
                ItemRegistry.FURLED_MAP.get(),
                ItemRegistry.ANCIENT_FURLED_MAP.get()
            )
            .addTag(ModTags.ADD_TO_LECTERN_AND_BOOKSHELF);

        tag(ItemTags.create(new ResourceLocation("minecraft", "chest_armor")))
            .addTag(ModTags.ARMOR_CHESTPLATES);

        tag(ItemTags.create(new ResourceLocation("minecraft", "dyeable")))
            .add(
                ItemRegistry.WIZARD_BOOTS.get(),
                ItemRegistry.WIZARD_LEGGINGS.get(),
                ItemRegistry.WIZARD_CHESTPLATE.get(),
                ItemRegistry.WIZARD_HELMET.get(),
                ItemRegistry.WIZARD_HAT.get(),
                ItemRegistry.NETHERITE_MAGE_BOOTS.get(),
                ItemRegistry.NETHERITE_MAGE_LEGGINGS.get(),
                ItemRegistry.NETHERITE_MAGE_CHESTPLATE.get(),
                ItemRegistry.NETHERITE_MAGE_HELMET.get()
            );

        tag(ItemTags.create(new ResourceLocation("minecraft", "foot_armor")))
            .addTag(ModTags.ARMOR_BOOTS);

        tag(ItemTags.FREEZE_IMMUNE_WEARABLES)
            .add(ItemRegistry.FROSTWARD_RING.get());

        tag(ItemTags.create(new ResourceLocation("minecraft", "head_armor")))
            .addTag(ModTags.ARMOR_HELMETS);

        tag(ItemTags.LECTERN_BOOKS)
            .addTag(ModTags.ADD_TO_LECTERN_AND_BOOKSHELF);

        tag(ItemTags.create(new ResourceLocation("minecraft", "leg_armor")))
            .addTag(ModTags.ARMOR_LEGGINGS);

        tag(ItemTags.SWORDS)
            .add(
                ItemRegistry.MAGEHUNTER.get(),
                ItemRegistry.KEEPER_FLAMBERGE.get(),
                ItemRegistry.SPELLBREAKER.get(),
                ItemRegistry.AMETHYST_RAPIER.get(),
                ItemRegistry.TEST_CLAYMORE.get(),
                ItemRegistry.MISERY.get(),
                ItemRegistry.LEGIONNAIRE_FLAMBERGE.get(),
                ItemRegistry.DECREPIT_SCYTHE.get(),
                ItemRegistry.HELLRAZOR.get(),
                ItemRegistry.ICE_GREATSWORD.get(),
                ItemRegistry.TWILIGHT_GALE.get()
            );

        tag(ItemTags.TRIMMABLE_ARMOR)
            .remove(ModTags.ARMOR_BOOTS, ModTags.ARMOR_LEGGINGS, ModTags.ARMOR_CHESTPLATES, ModTags.ARMOR_HELMETS);

        tag(ItemTags.create(new ResourceLocation("minecraft", "enchantable/crossbow")))
            .add(ItemRegistry.AUTOLOADER_CROSSBOW.get());

        tag(ItemTags.create(new ResourceLocation("minecraft", "enchantable/durability")))
            .add(ItemRegistry.AUTOLOADER_CROSSBOW.get());

        tag(ItemTags.create(new ResourceLocation("minecraft", "enchantable/sharp_weapon")))
            .addTag(ModTags.STAFF);

        tag(ItemTags.create(new ResourceLocation("minecraft", "enchantable/sword")))
            .addTag(ModTags.STAFF);

        tag(ItemTags.create(new ResourceLocation("minecraft", "enchantable/weapon")))
            .addTag(ModTags.STAFF);

        tag(Tags.Items.INGOTS)
            .add(ItemRegistry.ARCANE_INGOT.get())
            .addTag(ModTags.MITHRIL_INGOT)
            .addTag(ModTags.INGOTS_PYRIUM);

        tag(Tags.Items.RAW_MATERIALS)
            .addTag(ModTags.RAW_MATERIALS_MITHRIL);

        tag(ModTags.MITHRIL_INGOT)
            .add(ItemRegistry.MITHRIL_INGOT.get());

        tag(ModTags.INGOTS_PYRIUM)
            .add(ItemRegistry.PYRIUM_INGOT.get());

        tag(ModTags.RAW_MATERIALS_MITHRIL)
            .add(ItemRegistry.RAW_MITHRIL.get());

        tag(ItemTags.create(new ResourceLocation("forge", "tools/crossbow")))
            .add(ItemRegistry.AUTOLOADER_CROSSBOW.get());

        tag(ItemTags.create(new ResourceLocation("forge", "tools/melee_weapon")))
            .add(
                ItemRegistry.MAGEHUNTER.get(),
                ItemRegistry.KEEPER_FLAMBERGE.get(),
                ItemRegistry.SPELLBREAKER.get(),
                ItemRegistry.AMETHYST_RAPIER.get(),
                ItemRegistry.TEST_CLAYMORE.get(),
                ItemRegistry.MISERY.get(),
                ItemRegistry.LEGIONNAIRE_FLAMBERGE.get(),
                ItemRegistry.HELLRAZOR.get(),
                ItemRegistry.DECREPIT_SCYTHE.get()
            );

        tag(ItemTags.create(new ResourceLocation("forge", "tools/ranged_weapon")))
            .add(ItemRegistry.AUTOLOADER_CROSSBOW.get());

        tag(ModTags.CURIO_NECKLACE)
            .add(
                ItemRegistry.HEAVY_CHAIN.get(),
                ItemRegistry.CONJURERS_TALISMAN.get(),
                ItemRegistry.GREATER_CONJURERS_TALISMAN.get(),
                ItemRegistry.CONCENTRATION_AMULET.get(),
                ItemRegistry.AMETHYST_RESONANCE_NECKLACE.get(),
                ItemRegistry.TELEPORTATION_AMULET.get()
            )
            .addOptional(new ResourceLocation("irons_spellbooks", "enchanted_ward_amulet"));

        tag(ModTags.CURIO_RING)
            .add(
                ItemRegistry.MANA_RING.get(),
                ItemRegistry.COOLDOWN_RING.get(),
                ItemRegistry.CAST_TIME_RING.get(),
                ItemRegistry.SILVER_RING.get(),
                ItemRegistry.EMERALD_STONEPLATE_RING.get(),
                ItemRegistry.FIREWARD_RING.get(),
                ItemRegistry.FROSTWARD_RING.get(),
                ItemRegistry.POISONWARD_RING.get(),
                ItemRegistry.AFFINITY_RING.get(),
                ItemRegistry.INVISIBILITY_RING.get(),
                ItemRegistry.LURKER_RING.get(),
                ItemRegistry.VISIBILITY_RING.get(),
                ItemRegistry.SIGNET_OF_THE_BETRAYER.get(),
                ItemRegistry.WICKED_BONE_RING.get()
            )
            .addOptional(new ResourceLocation("irons_spellbooks", "expulsion_ring"));

        tag(ModTags.SPELLBOOK_CURIO)
            .add(
                ItemRegistry.WIMPY_SPELL_BOOK.get(),
                ItemRegistry.LEGENDARY_SPELL_BOOK.get(),
                ItemRegistry.NETHERITE_SPELL_BOOK.get(),
                ItemRegistry.DIAMOND_SPELL_BOOK.get(),
                ItemRegistry.GOLD_SPELL_BOOK.get(),
                ItemRegistry.IRON_SPELL_BOOK.get(),
                ItemRegistry.COPPER_SPELL_BOOK.get(),
                ItemRegistry.ROTTEN_SPELL_BOOK.get(),
                ItemRegistry.BLAZE_SPELL_BOOK.get(),
                ItemRegistry.DRAGONSKIN_SPELL_BOOK.get(),
                ItemRegistry.DRUIDIC_SPELL_BOOK.get(),
                ItemRegistry.VILLAGER_SPELL_BOOK.get(),
                ItemRegistry.EVOKER_SPELL_BOOK.get(),
                ItemRegistry.NECRONOMICON.get(),
                ItemRegistry.CURSED_DOLL_SPELLBOOK.get(),
                ItemRegistry.ICE_SPELL_BOOK.get()
            );
    }
}
