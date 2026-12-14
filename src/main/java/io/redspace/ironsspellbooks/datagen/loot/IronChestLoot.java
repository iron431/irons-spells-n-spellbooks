package io.redspace.ironsspellbooks.datagen.loot;

import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.datagen.worldgen.IronStructures;
import io.redspace.ironsspellbooks.loot.FurledMapLootFunction;
import io.redspace.ironsspellbooks.loot.RandomizeRingEnhancementFunction;
import io.redspace.ironsspellbooks.loot.RandomizeSpellFunction;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.registries.PotionRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.Filterable;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulators;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.ListOperation;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetContainerContents;
import net.minecraft.world.level.storage.loot.functions.SetInstrumentFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.functions.SetOminousBottleAmplifierFunction;
import net.minecraft.world.level.storage.loot.functions.SetPotionFunction;
import net.minecraft.world.level.storage.loot.functions.SetStewEffectFunction;
import net.minecraft.world.level.storage.loot.functions.SetWrittenBookPagesFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.BinomialDistributionGenerator;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.count;
import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.key;
import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.scroll;

public class IronChestLoot implements LootTableSubProvider {
    public static final ResourceKey<LootTable> ADDITIONAL_ANCIENT_CITY_LOOT = key("chests/additional_ancient_city_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_END_CITY_LOOT = key("chests/additional_end_city_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_GENERIC_LOOT = key("chests/additional_generic_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_GOOD_LOOT = key("chests/additional_good_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_LIBRARY_LOOT = key("chests/additional_library_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_NETHER_LOOT = key("chests/additional_nether_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_TREASURE_LOOT = key("chests/additional_treasure_loot");
    public static final ResourceKey<LootTable> CITADEL_TOMES = key("chests/citadel/citadel_tomes");
    public static final ResourceKey<LootTable> TRIAL_CHAMBERS_ADDITIONAL_OMINOUS_SPAWNER_CONSUMABLE_LOOT = key("chests/trial_chambers/additional_ominous_spawner_consumable_loot");
    public static final ResourceKey<LootTable> TRIAL_CHAMBERS_ADDITIONAL_OMINOUS_VAULT_LOOT = key("chests/trial_chambers/additional_ominous_vault_loot");
    public static final ResourceKey<LootTable> TRIAL_CHAMBERS_ADDITIONAL_REGULAR_SPAWNER_CONSUMABLE_LOOT = key("chests/trial_chambers/additional_regular_spawner_consumable_loot");
    public static final ResourceKey<LootTable> TRIAL_CHAMBERS_ADDITIONAL_REGULAR_VAULT_LOOT = key("chests/trial_chambers/additional_regular_vault_loot");
    public static final ResourceKey<LootTable> TRIAL_CHAMBERS_ADDITIONAL_TRIAL_CHEST_LOOT = key("chests/trial_chambers/additional_trial_chest_loot");
    public static final ResourceKey<LootTable> TRIAL_CHAMBERS_POT_REPLACEMENT = key("chests/trial_chambers/pot_replacement");

    private final HolderLookup.Provider registries;

    public IronChestLoot(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(ADDITIONAL_ANCIENT_CITY_LOOT, additionalAncientCityLoot());
        output.accept(ADDITIONAL_END_CITY_LOOT, additionalEndCityLoot());
        output.accept(ADDITIONAL_GENERIC_LOOT, additionalGenericLoot());
        output.accept(ADDITIONAL_GOOD_LOOT, additionalGoodLoot());
        output.accept(ADDITIONAL_LIBRARY_LOOT, additionalLibraryLoot());
        output.accept(ADDITIONAL_NETHER_LOOT, additionalNetherLoot());
        output.accept(ADDITIONAL_TREASURE_LOOT, additionalTreasureLoot());
        output.accept(key("chests/battleground/burial_loot"), battlegroundBurialLoot());
        output.accept(key("chests/battleground/piglin_camp"), battlegroundPiglinCamp());
        output.accept(key("chests/bookshelf_loot"), bookshelfLoot());
        output.accept(key("chests/catacombs/armory_loot"), catacombsArmoryLoot());
        output.accept(key("chests/catacombs/coffin_loot"), catacombsCoffinLoot());
        output.accept(key("chests/catacombs/dead_king_vault"), catacombsDeadKingVault());
        output.accept(key("chests/catacombs/hidden_trough_treasure"), catacombsHiddenTroughTreasure());
        output.accept(key("chests/catacombs/pot"), catacombsPot());
        output.accept(key("chests/catacombs/wall_loot"), catacombsWallLoot());
        output.accept(key("chests/citadel/citadel_bookshelf"), citadelCitadelBookshelf());
        output.accept(CITADEL_TOMES, citadelCitadelTomes());
        output.accept(key("chests/citadel/citadel_vault"), citadelCitadelVault());
        output.accept(key("chests/citadel/rampart_chest"), citadelRampartChest());
        output.accept(key("chests/citadel/rampart_supplies"), citadelRampartSupplies());
        output.accept(key("chests/citadel/spawner_reward"), citadelSpawnerReward());
        output.accept(key("chests/component_storage"), componentStorage());
        output.accept(key("chests/evoker_fort"), evokerFort());
        output.accept(key("chests/evoker_fort/guard_tower"), evokerFortGuardTower());
        output.accept(key("chests/filler_storage_loot"), fillerStorageLoot());
        output.accept(key("chests/generic_magic_treasure"), genericMagicTreasure());
        output.accept(key("chests/ice_spider_den/basement"), iceSpiderDenBasement());
        output.accept(key("chests/ice_spider_den/cask"), iceSpiderDenCask());
        output.accept(key("chests/ice_spider_den/dungeon"), iceSpiderDenDungeon());
        output.accept(key("chests/ice_spider_den/pot"), iceSpiderDenPot());
        output.accept(key("chests/ice_spider_den/spawner_reward"), iceSpiderDenSpawnerReward());
        output.accept(key("chests/ice_spider_den/tower"), iceSpiderDenTower());
        output.accept(key("chests/impaled_icebreaker/captain_quarters"), impaledIcebreakerCaptainQuarters());
        output.accept(key("chests/impaled_icebreaker/food_barrel"), impaledIcebreakerFoodBarrel());
        output.accept(key("chests/magic_bookshelf_loot"), magicBookshelfLoot());
        output.accept(key("chests/mangrove_hut"), mangroveHut());
        output.accept(key("chests/mangrove_hut/hidden_potion_storage"), mangroveHutHiddenPotionStorage());
        output.accept(key("chests/mangrove_hut/potion_ingredient_storage"), mangroveHutPotionIngredientStorage());
        output.accept(key("chests/mountain_tower/ice_barrel"), mountainTowerIceBarrel());
        output.accept(key("chests/mountain_tower/mountain_tower"), mountainTowerMountainTower());
        output.accept(key("chests/priest_house"), priestHouse());
        output.accept(key("chests/pyromancer_tower/burnt_chest"), pyromancerTowerBurntChest());
        output.accept(key("chests/pyromancer_tower/fire_ale_cask"), pyromancerTowerFireAleCask());
        output.accept(key("chests/pyromancer_tower/fire_ale_trove"), pyromancerTowerFireAleTrove());
        output.accept(key("chests/pyromancer_tower/old_cask"), pyromancerTowerOldCask());
        output.accept(key("chests/pyromancer_tower/pot"), pyromancerTowerPot());
        output.accept(key("chests/pyromancer_tower/pyromancer_basic_storage"), pyromancerTowerPyromancerBasicStorage());
        output.accept(key("chests/pyromancer_tower/pyromancer_supplies"), pyromancerTowerPyromancerSupplies());
        output.accept(key("chests/sewer_loot"), sewerLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_OMINOUS_SPAWNER_CONSUMABLE_LOOT, trialChambersAdditionalOminousSpawnerConsumableLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_OMINOUS_VAULT_LOOT, trialChambersAdditionalOminousVaultLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_REGULAR_SPAWNER_CONSUMABLE_LOOT, trialChambersAdditionalRegularSpawnerConsumableLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_REGULAR_VAULT_LOOT, trialChambersAdditionalRegularVaultLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_TRIAL_CHEST_LOOT, trialChambersAdditionalTrialChestLoot());
        output.accept(TRIAL_CHAMBERS_POT_REPLACEMENT, trialChambersPotReplacement());
        output.accept(key("chests/wheat"), wheat());
    }

    private LootTable.Builder additionalAncientCityLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 7)))
                .withPool(chance(0.15f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(chance(0.7f, scroll(0.3f, 1)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(table(IronGenericLoot.GOOD_INK)))
                .withPool(chance(0.1f, LootItem.lootTableItem(ItemRegistry.RUINED_BOOK.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())
                                      .when(LootItemRandomChanceCondition.randomChance(0.25f))))
                .withPool(chance(0.25f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())));
    }

    private LootTable.Builder additionalEndCityLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 0, 15)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(scroll(0.4f, 1))
                        .add(scroll(0.4f, 1, new SpellFilter(SchoolRegistry.ENDER.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(table(IronGenericLoot.RANDOM_ELIXIR).setWeight(8))
                        .add(potion(PotionRegistry.INSTANT_MANA_ONE))
                        .add(potion(PotionRegistry.INSTANT_MANA_TWO))
                        .add(potion(PotionRegistry.INSTANT_MANA_THREE))
                        .add(potion(PotionRegistry.INSTANT_MANA_FOUR)))
                .withPool(chance(0.3f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(chance(0.5f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(table(IronGenericLoot.GOOD_INK))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(chance(0.2f, item(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get(), 0, 3)));
    }

    private LootTable.Builder additionalGenericLoot() {
        return LootTable.lootTable()
                .withPool(chance(0.35f, item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 3)))
                .withPool(chance(0.15f, item(ItemRegistry.ARCANE_ESSENCE.get(), 3, 10)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.75f))
                        .add(scroll(0, 0.3f))
                        .add(EmptyLootItem.emptyItem().setWeight(3)))
                .withPool(chance(0.01f, LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get())))
                .withPool(chance(0.04f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(chance(0.05f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.1f))
                        .add(table(IronGenericLoot.POOR_INK)));
    }

    private LootTable.Builder additionalGoodLoot() {
        return LootTable.lootTable()
                .withPool(chance(0.85f, item(ItemRegistry.ARCANE_ESSENCE.get(), 2, 10)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0, 0.6f))
                        .add(EmptyLootItem.emptyItem().setWeight(2)))
                .withPool(chance(0.01f, LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get())))
                .withPool(chance(0.1f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(chance(0.15f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 4))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(table(IronGenericLoot.GOOD_INK)));
    }

    private LootTable.Builder additionalLibraryLoot() {
        return LootTable.lootTable()
                .withPool(chance(0.3f, item(ItemRegistry.ARCANE_ESSENCE.get(), 2, 15)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3, 5))
                        .add(scroll(0, 1))
                        .add(scroll(0, 1, new SpellFilter(SchoolRegistry.ENDER.get()))))
                .withPool(chance(0.3f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(chance(0.5f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(5))
                        .add(table(IronGenericLoot.GOOD_INK))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(chance(0.8f, item(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get(), 1, 3)));
    }

    private LootTable.Builder additionalNetherLoot() {
        return LootTable.lootTable()
                .withPool(chance(0.75f, item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 7)))
                .withPool(chance(0.075f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.6f))
                        .add(scroll(0.2f, 0.8f))
                        .add(scroll(0.2f, 0.8f, new SpellFilter(SchoolRegistry.FIRE.get()))))
                .withPool(chance(0.15f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())));
    }

    private LootTable.Builder additionalTreasureLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 2, 15)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0, 0.7f).setWeight(2))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(chance(0.3f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(chance(0.8f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .when(LootItemRandomChanceCondition.randomChance(0.3f))
                        .add(table(IronGenericLoot.GREAT_INK)))
                .withPool(chance(0.1f, item(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get(), 0, 3)));
    }

    private LootTable.Builder battlegroundBurialLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(Items.BONE).setWeight(5))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(5))
                        .add(item(Items.FLINT, 1, 3).setWeight(5))
                        .add(item(Items.NETHER_BRICK, 4, 9).setWeight(4))
                        .add(item(Items.GUNPOWDER, 3, 5).setWeight(6))
                        .add(LootItem.lootTableItem(Items.WITHER_ROSE).setWeight(3)))
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.CINDER_ESSENCE.get(), 0, 1)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.WITHER_SKELETON_SKULL))
                        .add(potion(Potions.HEALING).setWeight(2))
                        .add(potion(Potions.STRONG_HEALING))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(3))
                        .add(item(Items.DIAMOND, 1, 2).setWeight(5))
                        .add(item(Items.COPPER_INGOT, 3, 12).setWeight(5)))
                .withPool(LootPool.lootPool()
                        .add(imbuedSword(Items.DIAMOND_SWORD, 0.5f, 1, 20, 39))
                        .add(imbuedSword(Items.IRON_SWORD, 0.5f, 1, 20, 39))
                        .add(imbuedSword(Items.NETHERITE_SWORD, 0.5f, 1, 20, 39))
                        .add(LootItem.lootTableItem(Items.DIAMOND_HELMET)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.DIAMOND_CHESTPLATE)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.DIAMOND_LEGGINGS)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.DIAMOND_BOOTS)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(EmptyLootItem.emptyItem().setWeight(14)));
    }

    private LootTable.Builder battlegroundPiglinCamp() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(item(Items.PORKCHOP, 4, 12).setWeight(5))
                        .add(item(Items.CRIMSON_FUNGUS, 1, 2).setWeight(5))
                        .add(item(Items.FLINT, 1, 3).setWeight(5))
                        .add(item(Items.NETHER_BRICK, 4, 9).setWeight(4))
                        .add(item(Items.GUNPOWDER, 3, 5).setWeight(6))
                        .add(item(Items.SOUL_SOIL, 8, 22).setWeight(3)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(item(Items.GOLD_NUGGET, 4, 12))
                        .add(item(Items.IRON_NUGGET, 4, 12)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(LootItem.lootTableItem(Items.GOLDEN_SHOVEL))
                        .add(LootItem.lootTableItem(Items.GOLDEN_PICKAXE)));
    }

    private LootTable.Builder bookshelfLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 3))
                        .add(item(Items.PAPER, 2, 6).setWeight(8))
                        .add(item(Items.BOOK, 1, 2).setWeight(3))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 3)))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.7f))
                        .add(LootItem.lootTableItem(Items.WRITABLE_BOOK).setWeight(2))
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .setWeight(5)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, ConstantValue.exactly(30))))
                        .add(scroll(0, 0.5f)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 5))
                        .when(LootItemRandomChanceCondition.randomChance(0.7f))
                        .add(table(IronGenericLoot.POOR_INK)));
    }

    private LootTable.Builder catacombsArmoryLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3, 4))
                        .add(LootItem.lootTableItem(Items.STONE_SWORD).setWeight(3))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD))
                        .add(LootItem.lootTableItem(Items.BOW))
                        .add(LootItem.lootTableItem(Items.CROSSBOW)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(LootItem.lootTableItem(Items.CHAINMAIL_CHESTPLATE))
                        .add(LootItem.lootTableItem(Items.LEATHER_HELMET))
                        .add(LootItem.lootTableItem(Items.LEATHER_BOOTS))
                        .add(LootItem.lootTableItem(Items.IRON_HELMET))
                        .add(LootItem.lootTableItem(Items.LEATHER_CHESTPLATE)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.ARROW, 0, 32)));
    }

    private LootTable.Builder catacombsCoffinLoot() {
        return LootTable.lootTable()
                .withPool(chance(0.15f, LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(5))
                        .add(item(Items.BONE, 3, 5).setWeight(5))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(5))
                        .add(item(Items.GOLD_INGOT, 2, 5).setWeight(3))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(item(Items.EMERALD, 1, 3)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(scroll(0, 0.5f)))
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 5, 16)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(imbuedSword(Items.DIAMOND_SWORD, 0.2f, 0.75f, 20, 39))
                        .add(imbuedSword(Items.IRON_SWORD, 0.2f, 0.75f, 20, 39).setWeight(2))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.2f, 0.75f), new SpellFilter())))
                        .add(LootItem.lootTableItem(Items.IRON_HELMET)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.IRON_CHESTPLATE)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.IRON_LEGGINGS)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.IRON_BOOTS)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.DIAMOND_HELMET)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.DIAMOND_CHESTPLATE)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.DIAMOND_LEGGINGS)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.DIAMOND_BOOTS)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(EmptyLootItem.emptyItem().setWeight(7)));
    }

    private LootTable.Builder catacombsDeadKingVault() {
        return LootTable.lootTable()
                .withPool(chance(0.25f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(chance(0.5f, LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(item(Items.GOLD_INGOT, 2, 5))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(item(ItemRegistry.MAGIC_CLOTH.get(), 1, 2))
                        .add(item(ItemRegistry.ARCANE_INGOT.get(), 1, 2))
                        .add(item(Items.EMERALD, 1, 6)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(3))
                        .add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0.5f, 1))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(table(IronGenericLoot.REWARD_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(item(ItemRegistry.BLOOD_VIAL.get(), 1, 4)))
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.DEAD_KING_PHYLACTERY_SHARD.get(), 1, 3)));
    }

    private LootTable.Builder catacombsHiddenTroughTreasure() {
        return LootTable.lootTable()
                .withPool(chance(0.05f, LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get())))
                .withPool(LootPool.lootPool()
                        .add(scroll(0.3f, 1).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(12))
                        .add(item(Items.WHEAT, 1, 4).setWeight(5))
                        .add(LootItem.lootTableItem(Items.HAY_BLOCK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(item(Items.EMERALD, 1, 4).setWeight(5))
                        .add(LootItem.lootTableItem(Items.DIAMOND)));
    }

    private LootTable.Builder catacombsPot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(9))
                        .add(item(Items.EMERALD, 1, 5).setWeight(4))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 2, 7).setWeight(3))
                        .add(item(Items.BONE, 1, 3).setWeight(4))
                        .add(item(Items.COBWEB, 1, 2).setWeight(4))
                        .add(LootItem.lootTableItem(ItemRegistry.MUSIC_DISC_DEAD_KING_LULLABY.get()))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.SKELETON_SKULL)));
    }

    private LootTable.Builder catacombsWallLoot() {
        return LootTable.lootTable()
                .withPool(chance(0.25f, item(ItemRegistry.ARCANE_ESSENCE.get(), 0, 4)))
                .withPool(chance(0.05f, LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(scroll(0.15f, 0.65f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(2))
                        .add(table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(item(Items.EMERALD, 1, 3))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(item(Items.IRON_INGOT, 1, 4))
                        .add(item(Items.ROTTEN_FLESH, 1, 8).setWeight(2))
                        .add(item(Items.COBWEB, 1, 4).setWeight(2))
                        .add(item(Items.BONE, 2, 5).setWeight(2))
                        .add(item(Items.CHAIN, 1, 5)))
                .withPool(chance(0.35f, LootItem.lootTableItem(Items.SKELETON_SKULL)))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get()))
                        .add(imbuedSword(Items.DIAMOND_SWORD, 0.2f, 0.75f, 1, 10))
                        .add(imbuedSword(Items.IRON_SWORD, 0.2f, 0.75f, 1, 10).setWeight(2))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD)
                                      .setWeight(2)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.2f, 0.75f), new SpellFilter())))
                        .add(LootItem.lootTableItem(Items.CHAINMAIL_HELMET)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.CHAINMAIL_CHESTPLATE)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.IRON_LEGGINGS)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20))))
                        .add(LootItem.lootTableItem(Items.IRON_BOOTS)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 20)))));
    }

    private LootTable.Builder citadelCitadelBookshelf() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(Items.PAPER, 8, 16)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())
                                      .apply(SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(5, 0.05f)))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.CHAINED_BOOK.get())
                                      .apply(SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(2, 0.15f)))))
                .withPool(chance(0.01f, LootItem.lootTableItem(ItemRegistry.RUINED_BOOK.get())))
                .withPool(chance(0.2f, LootItem.lootTableItem(ItemRegistry.FLAME_STILL_BURNS_FRAGMENT.get())))
                .withPool(chance(0.05f, LootItem.lootTableItem(ItemRegistry.FURLED_MAP.get())
                        .apply(FurledMapLootFunction.builder(IronStructures.ANCIENT_BATTLEGROUND.location().toString(), "item.irons_spellbooks.ancient_battleground_map", Optional.of("minecraft:the_nether")))))
                .withPool(LootPool.lootPool()
                        .setRolls(BinomialDistributionGenerator.binomial(3, 0.25f))
                        .add(scroll(0, 1))
                        .add(scroll(0, 1, new SpellFilter(SchoolRegistry.FIRE.get()))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .apply(SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(8, 0.25f)))))
                .withPool(chance(0.5f, table(CITADEL_TOMES)));
    }

    private LootTable.Builder citadelCitadelTomes() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(citadelBook("construction_ledger"))
                        .add(citadelBook("soul_research"))
                        .add(citadelBook("planar_travel"))
                        .add(citadelBook("legion_war_journal"))
                        .add(citadelBook("armory_ledger"))
                        .add(citadelBook("training_manual"))
                        .add(citadelBook("cinderous_rituals"))
                        .add(citadelBook("architectural_diagrams"))
                        .add(citadelBook("fire_notes"))
                        .add(citadelBook("quarry"))
                        .add(citadelBook("complaint"))
                        .add(citadelBook("soul_warning")));
    }

    private LootTable.Builder citadelCitadelVault() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())
                                      .apply(SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(4, 0.25f)))))
                .withPool(chance(0.4f, LootItem.lootTableItem(ItemRegistry.FLAME_STILL_BURNS_FRAGMENT.get())))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.PYRIUM_INGOT.get())))
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 5, 16)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 4))
                        .add(scroll(0.5f, 1).setWeight(3))
                        .add(scroll(0.5f, 1, new SpellFilter(SchoolRegistry.FIRE.get())).setWeight(3))
                        .add(scroll(0, 0.5f, new SpellFilter(List.of(SpellRegistry.RAISE_HELL_SPELL.get())))
                                      .setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(4)))
                .withPool(chance(0.5f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(4))
                        .add(table(IronGenericLoot.REWARD_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(4))
                        .add(item(Items.DIAMOND, 1, 2).setWeight(6))
                        .add(item(ItemRegistry.MITHRIL_SCRAP.get(), 1, 2).setWeight(5))
                        .add(item(Items.NETHERITE_SCRAP, 1, 2).setWeight(3))
                        .add(item(Items.ANCIENT_DEBRIS, 1, 3).setWeight(3))
                        .add(LootItem.lootTableItem(Items.NETHERITE_INGOT).setWeight(2))
                        .add(item(Items.EMERALD, 2, 4).setWeight(8))
                        .add(item(Items.GOLD_INGOT, 4, 8).setWeight(10)));
    }

    private LootTable.Builder citadelRampartChest() {
        return LootTable.lootTable()
                .withPool(chance(0.25f, LootItem.lootTableItem(Items.OMINOUS_BOTTLE)
                        .apply(count(1))
                        .apply(SetOminousBottleAmplifierFunction.setAmplifier(UniformGenerator.between(0, 4)))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.KEEPER_FLAMBERGE.get())
                                      .setWeight(2)
                                      .when(LootItemRandomChanceCondition.randomChance(0.25f))
                                      .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.01f, 0.23f)))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.FLINT_AND_STEEL)
                                      .setWeight(2)
                                      .when(LootItemRandomChanceCondition.randomChance(0.55f))
                                      .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.1f, 0.4f)))))
                .withPool(LootPool.lootPool()
                        .add(item(Items.LANTERN, 0, 8)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(item(Items.SOUL_SAND, 4, 8))
                        .add(item(Items.BONE, 4, 8))
                        .add(item(Items.FLINT, 4, 8))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 2, 5)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.EMERALD, 4, 8))
                        .add(item(Items.DIAMOND, 1, 2))
                        .add(LootItem.lootTableItem(Items.ANCIENT_DEBRIS))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(LootPool.lootPool()
                        .add(item(Items.EMERALD, 4, 8))
                        .add(item(Items.DIAMOND, 1, 2))
                        .add(EmptyLootItem.emptyItem().setWeight(7))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(5))
                        .add(scroll(0.2f, 0.5f, new SpellFilter(SchoolRegistry.FIRE.get())).setWeight(13)));
    }

    private LootTable.Builder citadelRampartSupplies() {
        return LootTable.lootTable()
                .withPool(chance(0.1f, LootItem.lootTableItem(Items.OMINOUS_BOTTLE)
                        .apply(count(1))
                        .apply(SetOminousBottleAmplifierFunction.setAmplifier(UniformGenerator.between(0, 4)))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(LootItem.lootTableItem(Items.CROSSBOW)
                                      .setWeight(2)
                                      .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.15f, 0.35f)))))
                .withPool(LootPool.lootPool()
                        .add(item(Items.ARROW, 0, 32)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.LANTERN, 0, 8)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(item(Items.SOUL_SAND, 4, 8))
                        .add(item(Items.BONE, 4, 8))
                        .add(item(Items.FLINT, 4, 8))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 2, 5)));
    }

    private LootTable.Builder citadelSpawnerReward() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.CINDER_ESSENCE.get())));
    }

    private LootTable.Builder componentStorage() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 3))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 2))
                        .add(LootItem.lootTableItem(ItemRegistry.SHRIVING_STONE.get()))
                        .add(table(IronGenericLoot.ALL_FOCUSES)
                                      .setWeight(4)
                                      .apply(count(1, 5))));
    }

    private LootTable.Builder evokerFort() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(15))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 3).setWeight(5))
                        .add(item(Items.RAW_IRON, 0, 4).setWeight(5))
                        .add(LootItem.lootTableItem(Items.EXPERIENCE_BOTTLE).setWeight(5))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(2))
                        .add(item(Items.ARROW, 0, 4).setWeight(6))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(8)))
                .withPool(chance(0.45f, LootItem.lootTableItem(Items.GOAT_HORN)
                        .apply(SetInstrumentFunction.setInstrumentOptions(InstrumentTags.GOAT_HORNS))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(scroll(0.1f, 0.75f, new SpellFilter(SchoolRegistry.EVOCATION.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 5))
                        .add(table(IronGenericLoot.POOR_INK)))
                .withPool(chance(0.2f, table(IronGenericLoot.BASIC_CURIOS)));
    }

    private LootTable.Builder evokerFortGuardTower() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(LootItem.lootTableItem(Items.IRON_AXE))
                        .add(LootItem.lootTableItem(Items.CROSSBOW).setWeight(2)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.ARROW, 0, 32)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.TORCH, 0, 8)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.GOAT_HORN)
                                      .apply(SetInstrumentFunction.setInstrumentOptions(InstrumentTags.GOAT_HORNS))));
    }

    private LootTable.Builder fillerStorageLoot() {
        return LootTable.lootTable()
                .withPool(chance(0.35f, item(ItemRegistry.ARCANE_ESSENCE.get(), 0, 4)))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.02f))
                        .add(scroll(0.3f, 1))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(chance(0.25f, table(IronGenericLoot.POOR_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(4))
                        .add(LootItem.lootTableItem(Items.EMERALD))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(2))
                        .add(LootItem.lootTableItem(Items.APPLE).setWeight(2))
                        .add(LootItem.lootTableItem(Items.ROTTEN_FLESH).setWeight(5))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(8))
                        .add(LootItem.lootTableItem(Items.CHARCOAL).setWeight(3))
                        .add(EmptyLootItem.emptyItem().setWeight(6)));
    }

    private LootTable.Builder genericMagicTreasure() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 3, 13)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(scroll(0, 0.6f)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())
                                      .when(LootItemRandomChanceCondition.randomChance(0.3f))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(table(IronGenericLoot.ALL_FOCUSES).apply(count(1, 2))))
                .withPool(chance(0.2f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 4))
                        .add(table(IronGenericLoot.DECENT_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(6))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT).setWeight(8))
                        .add(item(Items.GOLD_INGOT, 1, 3).setWeight(5))
                        .add(item(Items.EMERALD, 1, 3).setWeight(3))
                        .add(item(Items.IRON_INGOT, 1, 4).setWeight(12)))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.4f))
                        .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0, 0.5f), new SpellFilter()))
                        .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(1, 15)))
                        .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.3f, 1)))
                        .add(imbuedSword(Items.DIAMOND_SWORD, 0.2f, 0.75f, 10, 39))
                        .add(imbuedSword(Items.IRON_SWORD, 0.2f, 0.75f, 10, 39).setWeight(2))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.2f, 0.75f), new SpellFilter())))
                        .add(LootItem.lootTableItem(Items.IRON_HELMET).setWeight(2))
                        .add(LootItem.lootTableItem(Items.IRON_CHESTPLATE).setWeight(2))
                        .add(LootItem.lootTableItem(Items.IRON_LEGGINGS).setWeight(2))
                        .add(LootItem.lootTableItem(Items.IRON_BOOTS).setWeight(2))
                        .add(LootItem.lootTableItem(Items.DIAMOND_HELMET))
                        .add(LootItem.lootTableItem(Items.DIAMOND_CHESTPLATE))
                        .add(LootItem.lootTableItem(Items.DIAMOND_LEGGINGS))
                        .add(LootItem.lootTableItem(Items.DIAMOND_BOOTS)));
    }

    private LootTable.Builder iceSpiderDenBasement() {
        return LootTable.lootTable()
                .withPool(chance(0.25f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(LootItem.lootTableItem(ItemRegistry.ICE_VENOM_VIAL.get())))
                .withPool(chance(0.6f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(6, 12))
                        .add(item(Items.SNOWBALL, 1, 2))
                        .add(item(Items.ICE, 2, 4))
                        .add(item(Items.COBWEB, 2, 4))
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get())))
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 10, 30)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(5))
                        .add(EmptyLootItem.emptyItem().setWeight(8))
                        .add(item(Items.EMERALD, 2, 3).setWeight(4))
                        .add(LootItem.lootTableItem(Items.DIAMOND)));
    }

    private LootTable.Builder iceSpiderDenCask() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(Items.HONEY_BOTTLE, 1, 4)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.GLASS_BOTTLE, 4, 10)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.SWEET_BERRIES, 5, 16)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.ICE, 15, 25)));
    }

    private LootTable.Builder iceSpiderDenDungeon() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.75f))
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, ConstantValue.exactly(30))))
                        .add(table(IronGenericLoot.DECENT_INK))
                        .add(scroll(0.2f, 0.5f, new SpellFilter(SchoolRegistry.ICE.get()))))
                .withPool(chance(0.1f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(chance(0.25f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(chance(0.15f, LootItem.lootTableItem(ItemRegistry.INVISIBILITY_ELIXIR.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(6, 12))
                        .add(item(Items.SNOWBALL, 1, 2))
                        .add(item(Items.ICE, 2, 4))
                        .add(item(Items.COBWEB, 2, 4))
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get())))
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 3, 12)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(EmptyLootItem.emptyItem().setWeight(8))
                        .add(item(Items.IRON_INGOT, 1, 2).setWeight(4))
                        .add(item(Items.EMERALD, 2, 3).setWeight(6))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(2)));
    }

    private LootTable.Builder iceSpiderDenPot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(6))
                        .add(item(Items.EMERALD, 1, 5).setWeight(4))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 2, 7).setWeight(3))
                        .add(item(Items.COBWEB, 1, 3).setWeight(4))
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get()).setWeight(7))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT)));
    }

    private LootTable.Builder iceSpiderDenSpawnerReward() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, ConstantValue.exactly(15))))
                        .add(table(IronGenericLoot.DECENT_INK))
                        .add(scroll(0, 0.5f, new SpellFilter(SchoolRegistry.ICE.get()))));
    }

    private LootTable.Builder iceSpiderDenTower() {
        return LootTable.lootTable()
                .withPool(chance(0.25f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(chance(0.25f, LootItem.lootTableItem(Items.SPYGLASS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0, 0.5f, new SpellFilter(SchoolRegistry.ICE.get())))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(6, 12))
                        .add(item(Items.SNOWBALL, 1, 2))
                        .add(item(Items.ICE, 2, 4))
                        .add(item(Items.COBWEB, 2, 4)))
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 5, 20)));
    }

    private LootTable.Builder impaledIcebreakerCaptainQuarters() {
        return LootTable.lootTable()
                .withPool(chance(0.25f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.BUNDLE)
                                      .apply(SetContainerContents.setContents(ContainerComponentManipulators.BUNDLE_CONTENTS).withEntry(item(Items.EMERALD, 42, 56)))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.ICE_CRYSTAL.get())))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.SPYGLASS)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.INK_EPIC.get())))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.GOAT_HORN)
                                      .apply(SetInstrumentFunction.setInstrumentOptions(ModTags.FOG_HORN))))
                .withPool(LootPool.lootPool()
                        .add(item(Items.PAPER, 27, 35)));
    }

    private LootTable.Builder impaledIcebreakerFoodBarrel() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 4))
                        .add(LootItem.lootTableItem(Items.MUSHROOM_STEW))
                        .add(LootItem.lootTableItem(Items.BEETROOT_SOUP))
                        .add(LootItem.lootTableItem(Items.RABBIT_STEW))
                        .add(LootItem.lootTableItem(Items.SUSPICIOUS_STEW)
                                      .apply(SetStewEffectFunction.stewEffect().withEffect(MobEffectRegistry.CHILLED, ConstantValue.exactly(30)))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.FISHING_ROD)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.BUCKET)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.PUFFERFISH)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.BREAD, 5, 9)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.COD, 3, 6)));
    }

    private LootTable.Builder magicBookshelfLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 2, 9)))
                .withPool(chance(0.05f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 3))
                        .add(item(Items.PAPER, 2, 6).setWeight(8))
                        .add(item(Items.BOOK, 1, 2).setWeight(3)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .when(LootItemRandomChanceCondition.randomChance(0.8f))
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .setWeight(5)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, ConstantValue.exactly(30))))
                        .add(scroll(0.1f, 0.75f)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 5))
                        .add(table(IronGenericLoot.DECENT_INK)))
                .withPool(chance(0.05f, item(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get(), 1, 2)));
    }

    private LootTable.Builder mangroveHut() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(10))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 3).setWeight(5))
                        .add(LootItem.lootTableItem(Items.NETHER_WART).setWeight(5))
                        .add(LootItem.lootTableItem(Items.BROWN_MUSHROOM).setWeight(5))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT).setWeight(2))
                        .add(LootItem.lootTableItem(Items.RED_MUSHROOM).setWeight(3))
                        .add(LootItem.lootTableItem(Items.FERN).setWeight(8)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(table(IronGenericLoot.RANDOM_POTION_OR_ELIXIR)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 5))
                        .add(table(IronGenericLoot.POOR_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(scroll(0.1f, 0.65f, new SpellFilter(SchoolRegistry.NATURE.get()))))
                .withPool(chance(0.4f, table(IronGenericLoot.BASIC_CURIOS)));
    }

    private LootTable.Builder mangroveHutHiddenPotionStorage() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(15))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(2)))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(2))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3, 5))
                        .add(table(IronGenericLoot.RANDOM_POTION_OR_ELIXIR)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 5))
                        .add(LootItem.lootTableItem(ItemRegistry.NETHERWARD_TINCTURE.get())));
    }

    private LootTable.Builder mangroveHutPotionIngredientStorage() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(10))
                        .add(LootItem.lootTableItem(Items.GLASS_BOTTLE).setWeight(20))
                        .add(potion(Potions.WATER).setWeight(5))
                        .add(LootItem.lootTableItem(Items.EMERALD)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(table(IronGenericLoot.RANDOM_POTION_OR_ELIXIR)));
    }

    private LootTable.Builder mountainTowerIceBarrel() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0, 0.75f, new SpellFilter(SchoolRegistry.ICE.get()))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .setWeight(4)
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.ICE.get()))))
                        .add(LootItem.lootTableItem(ItemRegistry.FROSTWARD_RING.get()))
                        .add(EmptyLootItem.emptyItem().setWeight(2)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(6, 12))
                        .add(item(Items.SNOWBALL, 1, 2))
                        .add(item(Items.ICE, 2, 4)));
    }

    private LootTable.Builder mountainTowerMountainTower() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(15))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 3).setWeight(5))
                        .add(item(Items.PAPER, 1, 5).setWeight(5))
                        .add(LootItem.lootTableItem(Items.RABBIT_STEW).setWeight(5))
                        .add(LootItem.lootTableItem(Items.AMETHYST_SHARD).setWeight(6))
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get()).setWeight(8)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.GOAT_HORN)
                                      .apply(SetInstrumentFunction.setInstrumentOptions(InstrumentTags.GOAT_HORNS))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(scroll(0.1f, 0.75f, new SpellFilter(SchoolRegistry.ICE.get()))))
                .withPool(chance(0.3f, LootItem.lootTableItem(ItemRegistry.FURLED_MAP.get())
                        .apply(FurledMapLootFunction.builder(IronStructures.IMPALED_ICEBREAKER.location().toString(), "item.irons_spellbooks.failed_arctic_voyage_map", Optional.empty()))))
                .withPool(chance(0.3f, table(IronGenericLoot.BASIC_CURIOS)));
    }

    private LootTable.Builder priestHouse() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(potion(Potions.STRONG_HEALING))
                        .add(potion(Potions.HEALING)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 4))
                        .add(table(IronGenericLoot.POOR_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(scroll(0.1f, 0.65f, new SpellFilter(SchoolRegistry.HOLY.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(12))
                        .add(LootItem.lootTableItem(Items.EMERALD))
                        .add(LootItem.lootTableItem(ItemRegistry.DIVINE_PEARL.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()))
                        .add(LootItem.lootTableItem(Items.PAPER)));
    }

    private LootTable.Builder pyromancerTowerBurntChest() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(Items.GUNPOWDER, 7, 16)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.CHARCOAL, 7, 16)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.GHAST_TEAR)))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.FIRE.get()))))
                        .add(scroll(0.6f, 1, new SpellFilter(SchoolRegistry.FIRE.get()))));
    }

    private LootTable.Builder pyromancerTowerFireAleCask() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(LootItem.lootTableItem(ItemRegistry.FIRE_ALE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3, 9))
                        .add(LootItem.lootTableItem(Items.GLASS_BOTTLE))
                        .add(potion(Potions.WATER))
                        .add(LootItem.lootTableItem(Items.PUMPKIN))
                        .add(LootItem.lootTableItem(Items.SUGAR))
                        .add(LootItem.lootTableItem(Items.HONEYCOMB))
                        .add(LootItem.lootTableItem(Items.FERMENTED_SPIDER_EYE))
                        .add(LootItem.lootTableItem(Items.WHEAT))
                        .add(LootItem.lootTableItem(Items.WATER_BUCKET)));
    }

    private LootTable.Builder pyromancerTowerFireAleTrove() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(5, 9))
                        .add(LootItem.lootTableItem(ItemRegistry.FIRE_ALE.get())))
                .withPool(LootPool.lootPool()
                        .add(item(Items.GLASS_BOTTLE, 5, 9)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.EMERALD, 8, 17)));
    }

    private LootTable.Builder pyromancerTowerOldCask() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(item(Items.HONEYCOMB, 1, 2))
                        .add(LootItem.lootTableItem(Items.FERMENTED_SPIDER_EYE))
                        .add(item(Items.WHEAT, 3, 8))
                        .add(item(Items.SUGAR, 2, 4))
                        .add(item(Items.BEETROOT_SEEDS, 2, 4)))
                .withPool(LootPool.lootPool()
                        .add(item(Items.GLASS_BOTTLE, 8, 24)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(potion(Potions.WATER).when(LootItemRandomChanceCondition.randomChance(0.2f))));
    }

    private LootTable.Builder pyromancerTowerPot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(6))
                        .add(item(Items.EMERALD, 1, 5).setWeight(4))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 2, 7).setWeight(3))
                        .add(item(Items.CHARCOAL, 1, 3).setWeight(4))
                        .add(item(Items.COBWEB, 1, 2).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.FIRE_ALE.get()).setWeight(7))
                        .add(LootItem.lootTableItem(Items.GOLD_INGOT))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT)));
    }

    private LootTable.Builder pyromancerTowerPyromancerBasicStorage() {
        return LootTable.lootTable()
                .withPool(chance(0.4f, scroll(0, 0.4f, new SpellFilter(SchoolRegistry.FIRE.get()))))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.1f))
                        .add(LootItem.lootTableItem(ItemRegistry.MAGIC_CLOTH.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 3))
                        .add(table(IronGenericLoot.POOR_INK))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 0, 4))
                        .add(item(Items.BOOK, 1, 2).setWeight(2))
                        .add(item(Items.PAPER, 1, 3).setWeight(5))
                        .add(item(Items.COBWEB, 1, 4).setWeight(8))
                        .add(EmptyLootItem.emptyItem().setWeight(6))
                        .add(item(Items.CANDLE, 2, 4).setWeight(6)))
                .withPool(chance(0.075f, table(IronGenericLoot.BASIC_CURIOS)));
    }

    private LootTable.Builder pyromancerTowerPyromancerSupplies() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(15))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 3).setWeight(5))
                        .add(LootItem.lootTableItem(Items.CANDLE).setWeight(5))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(5))
                        .add(LootItem.lootTableItem(Items.PUMPKIN).setWeight(2))
                        .add(LootItem.lootTableItem(Items.OBSIDIAN).setWeight(3))
                        .add(LootItem.lootTableItem(Items.BLAZE_ROD).setWeight(8)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 5))
                        .add(table(IronGenericLoot.POOR_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(scroll(0.1f, 0.65f, new SpellFilter(SchoolRegistry.FIRE.get()))))
                .withPool(chance(0.4f, table(IronGenericLoot.BASIC_CURIOS)));
    }

    private LootTable.Builder sewerLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(Items.EMERALD, 1, 3))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.TURTLE_EGG))
                        .add(EmptyLootItem.emptyItem().setWeight(5)))
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 12)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(item(Items.ROTTEN_FLESH, 2, 3))
                        .add(item(Items.SLIME_BALL, 2, 6))
                        .add(item(Items.BONE, 1, 4)));
    }

    private LootTable.Builder trialChambersAdditionalOminousSpawnerConsumableLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(25))
                        .add(potion(PotionRegistry.INSTANT_MANA_TWO).setWeight(6))
                        .add(potion(PotionRegistry.INSTANT_MANA_THREE).setWeight(8))
                        .add(potion(PotionRegistry.INSTANT_MANA_FOUR).setWeight(4))
                        .add(table(IronGenericLoot.RANDOM_ELIXIR).setWeight(4)));
    }

    private LootTable.Builder trialChambersAdditionalOminousVaultLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(25))
                        .add(LootItem.lootTableItem(ItemRegistry.AUTOLOADER_CROSSBOW.get()).setWeight(8))
                        .add(LootItem.lootTableItem(ItemRegistry.WEAPON_PARTS.get()).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.UPGRADE_ORB.get()).setWeight(7))
                        .add(scroll(0.8f, 1).setWeight(12)))
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(8))
                        .add(scroll(0.5f, 1).setWeight(8))
                        .add(table(IronGenericLoot.GREAT_INK).setWeight(5))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 10, 20).setWeight(3)))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.075f))
                        .add(LootItem.lootTableItem(ItemRegistry.EXPULSION_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.VISIBILITY_RING.get())));
    }

    private LootTable.Builder trialChambersAdditionalRegularSpawnerConsumableLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(25))
                        .add(potion(PotionRegistry.INSTANT_MANA_ONE).setWeight(8))
                        .add(potion(PotionRegistry.INSTANT_MANA_TWO).setWeight(8)));
    }

    private LootTable.Builder trialChambersAdditionalRegularVaultLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(10))
                        .add(scroll(0.25f, 0.75f).setWeight(8))
                        .add(table(IronGenericLoot.GOOD_INK)
                                      .setWeight(5)
                                      .apply(count(1, 2)))
                        .add(table(IronGenericLoot.BASIC_CURIOS).setWeight(3))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 10, 20).setWeight(3)))
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem().setWeight(8))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(2)));
    }

    private LootTable.Builder trialChambersAdditionalTrialChestLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 4).setWeight(4))
                        .add(LootItem.lootTableItem(ItemRegistry.MAGIC_CLOTH.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.75f))
                        .add(scroll(0, 0.7f))
                        .add(EmptyLootItem.emptyItem().setWeight(3)))
                .withPool(chance(0.08f, LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(chance(0.075f, table(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.2f))
                        .add(table(IronGenericLoot.RANDOM_ELIXIR))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 4))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(table(IronGenericLoot.GOOD_INK)));
    }

    private LootTable.Builder trialChambersPotReplacement() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(item(ItemRegistry.ARCANE_ESSENCE.get(), 1, 7).setWeight(15))
                        .add(scroll(0, 0.75f).setWeight(4)));
    }

    private LootTable.Builder wheat() {
        return LootTable.lootTable()
                .withPool(chance(0.25f, LootItem.lootTableItem(Items.PUMPKIN)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(12))
                        .add(item(Items.WHEAT, 1, 4).setWeight(5))
                        .add(LootItem.lootTableItem(Items.HAY_BLOCK)));
    }

    private static LootPool.Builder chance(float probability, LootPoolEntryContainer.Builder<?> entry) {
        return LootPool.lootPool()
                .when(LootItemRandomChanceCondition.randomChance(probability))
                .add(entry);
    }

    private static LootPoolSingletonContainer.Builder<?> item(ItemLike item, float min, float max) {
        return LootItem.lootTableItem(item).apply(count(min, max));
    }

    private static LootPoolSingletonContainer.Builder<?> table(ResourceKey<LootTable> table) {
        return NestedLootTable.lootTableReference(table);
    }

    private static LootPoolSingletonContainer.Builder<?> potion(Holder<Potion> potion) {
        return LootItem.lootTableItem(Items.POTION).apply(SetPotionFunction.setPotion(potion));
    }

    private LootPoolSingletonContainer.Builder<?> imbuedSword(ItemLike sword, float minQuality, float maxQuality, float minLevel, float maxLevel) {
        return LootItem.lootTableItem(sword)
                .apply(RandomizeSpellFunction.builder(UniformGenerator.between(minQuality, maxQuality), new SpellFilter()))
                .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(minLevel, maxLevel)));
    }

    private static LootPoolSingletonContainer.Builder<?> citadelBook(String page) {
        var title = Component.translatable("lore.citadel_book.title").withStyle(Style.EMPTY.withItalic(false));
        var text = Component.translatable("lore.citadel_book." + page).withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(true));
        return LootItem.lootTableItem(Items.WRITTEN_BOOK)
                .apply(SetNameFunction.setName(title, SetNameFunction.Target.CUSTOM_NAME))
                .apply(insertPage(text));
    }

    private static LootItemFunction.Builder insertPage(Component page) {
        // The anonymous subclass reaches the protected constructor; vanilla has no builder.
        return () -> new SetWrittenBookPagesFunction(List.of(), List.of(Filterable.passThrough(page)), new ListOperation.Insert(0)) {
        };
    }
}
