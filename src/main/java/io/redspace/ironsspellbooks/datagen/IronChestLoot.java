package io.redspace.ironsspellbooks.datagen;

import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.loot.FurledMapLootFunction;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.registries.PotionRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulators;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.SetContainerContents;
import net.minecraft.world.level.storage.loot.functions.SetInstrumentFunction;
import net.minecraft.world.level.storage.loot.functions.SetPotionFunction;
import net.minecraft.world.level.storage.loot.functions.SetStewEffectFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Optional;
import java.util.function.BiConsumer;

import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.count;
import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.key;
import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.scroll;

public class IronChestLoot implements LootTableSubProvider {
    public static final ResourceKey<LootTable> ADDITIONAL_ANCIENT_CITY_LOOT = key("chests/additional_ancient_city_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_END_CITY_LOOT = key("chests/additional_end_city_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_GENERIC_LOOT = key("chests/additional_generic_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_GOOD_LOOT = key("chests/additional_good_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_LIBRARY_LOOT = key("chests/additional_library_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_NETHER_LOOT = key("chests/additional_nether_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_TREASURE_LOOT = key("chests/additional_treasure_loot");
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
        output.accept(key("chests/bookshelf_loot"), bookshelfLoot());
        output.accept(key("chests/component_storage"), componentStorage());
        output.accept(key("chests/evoker_fort"), evokerFort());
        output.accept(key("chests/ice_spider_den/basement"), iceSpiderDenBasement());
        output.accept(key("chests/ice_spider_den/cask"), iceSpiderDenCask());
        output.accept(key("chests/ice_spider_den/dungeon"), iceSpiderDenDungeon());
        output.accept(key("chests/ice_spider_den/spawner_reward"), iceSpiderDenSpawnerReward());
        output.accept(key("chests/ice_spider_den/tower"), iceSpiderDenTower());
        output.accept(key("chests/impaled_icebreaker/captain_quarters"), impaledIcebreakerCaptainQuarters());
        output.accept(key("chests/impaled_icebreaker/food_barrel"), impaledIcebreakerFoodBarrel());
        output.accept(key("chests/magic_bookshelf_loot"), magicBookshelfLoot());
        output.accept(key("chests/mangrove_hut"), mangroveHut());
        output.accept(key("chests/mangrove_hut/hidden_potion_storage"), mangroveHutHiddenPotionStorage());
        output.accept(key("chests/mangrove_hut/potion_ingredient_storage"), mangroveHutPotionIngredientStorage());
        output.accept(key("chests/mountain_tower/mountain_tower"), mountainTowerMountainTower());
        output.accept(key("chests/pyromancer_tower/pyromancer_supplies"), pyromancerTowerPyromancerSupplies());
        output.accept(key("chests/sewer_loot"), sewerLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_OMINOUS_SPAWNER_CONSUMABLE_LOOT, trialChambersAdditionalOminousSpawnerConsumableLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_OMINOUS_VAULT_LOOT, trialChambersAdditionalOminousVaultLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_REGULAR_SPAWNER_CONSUMABLE_LOOT, trialChambersAdditionalRegularSpawnerConsumableLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_REGULAR_VAULT_LOOT, trialChambersAdditionalRegularVaultLoot());
        output.accept(TRIAL_CHAMBERS_ADDITIONAL_TRIAL_CHEST_LOOT, trialChambersAdditionalTrialChestLoot());
        output.accept(TRIAL_CHAMBERS_POT_REPLACEMENT, trialChambersPotReplacement());
    }

    private LootTable.Builder additionalAncientCityLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      
                                      .apply(count(1, 7))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.7f))
                        .add(scroll(0.3f, 1)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.1f))
                        .add(LootItem.lootTableItem(ItemRegistry.RUINED_BOOK.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())
                                      .when(LootItemRandomChanceCondition.randomChance(0.25f))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())));
    }

    private LootTable.Builder additionalEndCityLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(0, 15))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(scroll(0.4f, 1))
                        .add(scroll(0.4f, 1, new SpellFilter(SchoolRegistry.ENDER.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.RANDOM_ELIXIR).setWeight(8))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_ONE)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_TWO)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_THREE)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_FOUR))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.3f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.5f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.2f))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get()).apply(count(0, 3))));
    }

    private LootTable.Builder additionalGenericLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(1, 3))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(3, 10))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.75f))
                        .add(scroll(0, 0.3f))
                        .add(EmptyLootItem.emptyItem().setWeight(3)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.01f))
                        .add(LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.04f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.05f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.1f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.POOR_INK)));
    }

    private LootTable.Builder additionalGoodLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.85f))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(2, 10))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0, 0.6f))
                        .add(EmptyLootItem.emptyItem().setWeight(2)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.01f))
                        .add(LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.1f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 4))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)));
    }

    private LootTable.Builder additionalLibraryLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.3f))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(2, 15))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3, 5))
                        .add(scroll(0, 1))
                        .add(scroll(0, 1, new SpellFilter(SchoolRegistry.ENDER.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.3f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.5f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(5))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.8f))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get()).apply(count(1, 3))));
    }

    private LootTable.Builder additionalNetherLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.75f))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      
                                      .apply(count(1, 7))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.075f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.6f))
                        .add(scroll(0.2f, 0.8f))
                        .add(scroll(0.2f, 0.8f, new SpellFilter(SchoolRegistry.FIRE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())));
    }

    private LootTable.Builder additionalTreasureLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(2, 15))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0, 0.7f).setWeight(2))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.3f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.8f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .when(LootItemRandomChanceCondition.randomChance(0.3f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GREAT_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.1f))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get()).apply(count(0, 3))));
    }

    private LootTable.Builder bookshelfLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 3))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(8).apply(count(2, 6)))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(3).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      
                                      .apply(count(1, 3))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.7f))
                        .add(LootItem.lootTableItem(Items.WRITABLE_BOOK).setWeight(2))
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .setWeight(5)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, ConstantValue.exactly(30))))
                        .add(scroll(0, 0.5f)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 5))
                        .when(LootItemRandomChanceCondition.randomChance(0.7f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.POOR_INK)));
    }

    private LootTable.Builder componentStorage() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 3))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      
                                      .apply(count(1, 2)))
                        .add(LootItem.lootTableItem(ItemRegistry.SHRIVING_STONE.get()))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.ALL_FOCUSES)
                                      .setWeight(4)
                                      .apply(count(1, 5))));
    }

    private LootTable.Builder evokerFort() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(15))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(5)
                                      .apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.RAW_IRON).setWeight(5).apply(count(0, 4)))
                        .add(LootItem.lootTableItem(Items.EXPERIENCE_BOTTLE).setWeight(5))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(2))
                        .add(LootItem.lootTableItem(Items.ARROW).setWeight(6).apply(count(0, 4)))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(8)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.45f))
                        .add(LootItem.lootTableItem(Items.GOAT_HORN)
                                      .apply(SetInstrumentFunction.setInstrumentOptions(InstrumentTags.GOAT_HORNS))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(scroll(0.1f, 0.75f, new SpellFilter(SchoolRegistry.EVOCATION.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 5))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.POOR_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.2f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)));
    }

    private LootTable.Builder iceSpiderDenBasement() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(LootItem.lootTableItem(ItemRegistry.ICE_VENOM_VIAL.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.6f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(6, 12))
                        .add(LootItem.lootTableItem(Items.SNOWBALL).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.ICE).apply(count(2, 4)))
                        .add(LootItem.lootTableItem(Items.COBWEB).apply(count(2, 4)))
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(10, 30))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(5))
                        .add(EmptyLootItem.emptyItem().setWeight(8))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(4).apply(count(2, 3)))
                        .add(LootItem.lootTableItem(Items.DIAMOND)));
    }

    private LootTable.Builder iceSpiderDenCask() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.HONEY_BOTTLE).apply(count(1, 4))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GLASS_BOTTLE).apply(count(4, 10))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.SWEET_BERRIES).apply(count(5, 16))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.ICE).apply(count(15, 25))));
    }

    private LootTable.Builder iceSpiderDenDungeon() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.75f))
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, ConstantValue.exactly(30))))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.DECENT_INK))
                        .add(scroll(0.2f, 0.5f, new SpellFilter(SchoolRegistry.ICE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.1f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(LootItem.lootTableItem(ItemRegistry.INVISIBILITY_ELIXIR.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(6, 12))
                        .add(LootItem.lootTableItem(Items.SNOWBALL).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.ICE).apply(count(2, 4)))
                        .add(LootItem.lootTableItem(Items.COBWEB).apply(count(2, 4)))
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(3, 12))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(EmptyLootItem.emptyItem().setWeight(8))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(4).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(6).apply(count(2, 3)))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(2)));
    }

    private LootTable.Builder iceSpiderDenSpawnerReward() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, ConstantValue.exactly(15))))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.DECENT_INK))
                        .add(scroll(0, 0.5f, new SpellFilter(SchoolRegistry.ICE.get()))));
    }

    private LootTable.Builder iceSpiderDenTower() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(LootItem.lootTableItem(Items.SPYGLASS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0, 0.5f, new SpellFilter(SchoolRegistry.ICE.get())))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(6, 12))
                        .add(LootItem.lootTableItem(Items.SNOWBALL).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.ICE).apply(count(2, 4)))
                        .add(LootItem.lootTableItem(Items.COBWEB).apply(count(2, 4))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(5, 20))));
    }

    private LootTable.Builder impaledIcebreakerCaptainQuarters() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.BUNDLE)
                                      .apply(SetContainerContents.setContents(ContainerComponentManipulators.BUNDLE_CONTENTS).withEntry(LootItem.lootTableItem(Items.EMERALD).apply(count(42, 56))))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ICE_CRYSTAL.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.SPYGLASS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_EPIC.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GOAT_HORN)
                                      .apply(SetInstrumentFunction.setInstrumentOptions(ModTags.FOG_HORN))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.PAPER).apply(count(27, 35))));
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
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.FISHING_ROD)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.BUCKET)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.PUFFERFISH)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.BREAD).apply(count(5, 9))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.COD).apply(count(3, 6))));
    }

    private LootTable.Builder magicBookshelfLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(2, 9))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.05f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 3))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(8).apply(count(2, 6)))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(3).apply(count(1, 2))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .when(LootItemRandomChanceCondition.randomChance(0.8f))
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .setWeight(5)
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, ConstantValue.exactly(30))))
                        .add(scroll(0.1f, 0.75f)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 5))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.DECENT_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get()).apply(count(1, 2))));
    }

    private LootTable.Builder mangroveHut() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(10))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(5)
                                      .apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.NETHER_WART).setWeight(5))
                        .add(LootItem.lootTableItem(Items.BROWN_MUSHROOM).setWeight(5))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT).setWeight(2))
                        .add(LootItem.lootTableItem(Items.RED_MUSHROOM).setWeight(3))
                        .add(LootItem.lootTableItem(Items.FERN).setWeight(8)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.RANDOM_POTION_OR_ELIXIR)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 5))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.POOR_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(scroll(0.1f, 0.65f, new SpellFilter(SchoolRegistry.NATURE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.4f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)));
    }

    private LootTable.Builder mangroveHutHiddenPotionStorage() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(15))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(2)))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(2))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3, 5))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.RANDOM_POTION_OR_ELIXIR)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 5))
                        .add(LootItem.lootTableItem(ItemRegistry.NETHERWARD_TINCTURE.get())));
    }

    private LootTable.Builder mangroveHutPotionIngredientStorage() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(10))
                        .add(LootItem.lootTableItem(Items.GLASS_BOTTLE).setWeight(20))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .setWeight(5)
                                      .apply(SetPotionFunction.setPotion(Potions.WATER)))
                        .add(LootItem.lootTableItem(Items.EMERALD)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.RANDOM_POTION_OR_ELIXIR)));
    }

    private LootTable.Builder mountainTowerMountainTower() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(15))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(5)
                                      .apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(5).apply(count(1, 5)))
                        .add(LootItem.lootTableItem(Items.RABBIT_STEW).setWeight(5))
                        .add(LootItem.lootTableItem(Items.AMETHYST_SHARD).setWeight(6))
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get()).setWeight(8)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GOAT_HORN)
                                      .apply(SetInstrumentFunction.setInstrumentOptions(InstrumentTags.GOAT_HORNS))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(scroll(0.1f, 0.75f, new SpellFilter(SchoolRegistry.ICE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.3f))
                        .add(LootItem.lootTableItem(ItemRegistry.FURLED_MAP.get())
                                      .apply(FurledMapLootFunction.builder(IronStructures.IMPALED_ICEBREAKER.location().toString(), "item.irons_spellbooks.failed_arctic_voyage_map", Optional.empty()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.3f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)));
    }

    private LootTable.Builder pyromancerTowerPyromancerSupplies() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(15))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(5)
                                      .apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.CANDLE).setWeight(5))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(5))
                        .add(LootItem.lootTableItem(Items.PUMPKIN).setWeight(2))
                        .add(LootItem.lootTableItem(Items.OBSIDIAN).setWeight(3))
                        .add(LootItem.lootTableItem(Items.BLAZE_ROD).setWeight(8)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 5))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.POOR_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(scroll(0.1f, 0.65f, new SpellFilter(SchoolRegistry.FIRE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.4f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)));
    }

    private LootTable.Builder sewerLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.TURTLE_EGG))
                        .add(EmptyLootItem.emptyItem().setWeight(5)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(1, 12))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootItem.lootTableItem(Items.ROTTEN_FLESH).apply(count(2, 3)))
                        .add(LootItem.lootTableItem(Items.SLIME_BALL).apply(count(2, 6)))
                        .add(LootItem.lootTableItem(Items.BONE).apply(count(1, 4))));
    }

    private LootTable.Builder trialChambersAdditionalOminousSpawnerConsumableLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(25))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .setWeight(6)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_TWO)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .setWeight(8)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_THREE)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .setWeight(4)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_FOUR)))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.RANDOM_ELIXIR).setWeight(4)));
    }

    private LootTable.Builder trialChambersAdditionalOminousVaultLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(25))
                        .add(LootItem.lootTableItem(ItemRegistry.AUTOLOADER_CROSSBOW.get()).setWeight(8))
                        .add(LootItem.lootTableItem(ItemRegistry.WEAPON_PARTS.get()).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.UPGRADE_ORB.get()).setWeight(7))
                        .add(scroll(0.8f, 1).setWeight(12)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(8))
                        .add(scroll(0.5f, 1).setWeight(8))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GREAT_INK).setWeight(5))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(3)
                                      .apply(count(10, 20))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.075f))
                        .add(LootItem.lootTableItem(ItemRegistry.EXPULSION_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.VISIBILITY_RING.get())));
    }

    private LootTable.Builder trialChambersAdditionalRegularSpawnerConsumableLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(25))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .setWeight(8)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_ONE)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .setWeight(8)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_TWO))));
    }

    private LootTable.Builder trialChambersAdditionalRegularVaultLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(10))
                        .add(scroll(0.25f, 0.75f).setWeight(8))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)
                                      .setWeight(5)
                                      .apply(count(1, 2)))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS).setWeight(3))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(3)
                                      .apply(count(10, 20))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(8))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(2)));
    }

    private LootTable.Builder trialChambersAdditionalTrialChestLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(4)
                                      .apply(count(1, 4)))
                        .add(LootItem.lootTableItem(ItemRegistry.MAGIC_CLOTH.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.75f))
                        .add(scroll(0, 0.7f))
                        .add(EmptyLootItem.emptyItem().setWeight(3)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.08f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.075f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .when(LootItemRandomChanceCondition.randomChance(0.2f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.RANDOM_ELIXIR))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 4))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)));
    }

    private LootTable.Builder trialChambersPotReplacement() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(15)
                                      .apply(count(1, 7)))
                        .add(scroll(0, 0.75f).setWeight(4)));
    }
}
