package io.redspace.ironsspellbooks.datagen;

import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.loot.FurledMapLootFunction;
import io.redspace.ironsspellbooks.loot.RandomizeRingEnhancementFunction;
import io.redspace.ironsspellbooks.loot.RandomizeSpellFunction;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.PotionRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.Filterable;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.ListOperation;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetInstrumentFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.functions.SetOminousBottleAmplifierFunction;
import net.minecraft.world.level.storage.loot.functions.SetPotionFunction;
import net.minecraft.world.level.storage.loot.functions.SetWrittenBookPagesFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.BinomialDistributionGenerator;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.count;
import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.key;
import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.lootingChance;
import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.scroll;

public class IronGenericLoot implements LootTableSubProvider {
    public static final ResourceKey<LootTable> CITADEL_TOMES = key("chests/citadel/citadel_tomes");
    public static final ResourceKey<LootTable> ADDITIONAL_BLAZE_LOOT = key("entities/additional_blaze_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_DRAGON_LOOT = key("entities/additional_dragon_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_EVOKER_LOOT = key("entities/additional_evoker_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_HOGLIN_LOOT = key("entities/additional_hoglin_loot");
    public static final ResourceKey<LootTable> ADDITIONAL_STRAY_LOOT = key("entities/additional_stray_loot");
    public static final ResourceKey<LootTable> ALL_FOCUSES = key("magic_items/all_focuses");
    public static final ResourceKey<LootTable> BASIC_CURIOS = key("magic_items/basic_curios");
    public static final ResourceKey<LootTable> DECENT_INK = key("magic_items/decent_ink");
    public static final ResourceKey<LootTable> GOOD_INK = key("magic_items/good_ink");
    public static final ResourceKey<LootTable> GREAT_INK = key("magic_items/great_ink");
    public static final ResourceKey<LootTable> POOR_INK = key("magic_items/poor_ink");
    public static final ResourceKey<LootTable> RANDOM_ELIXIR = key("magic_items/random_elixir");
    public static final ResourceKey<LootTable> RANDOM_POTION = key("magic_items/random_potion");
    public static final ResourceKey<LootTable> RANDOM_POTION_OR_ELIXIR = key("magic_items/random_potion_or_elixir");
    public static final ResourceKey<LootTable> REWARD_INK = key("magic_items/reward_ink");
    public static final ResourceKey<LootTable> TINCTURE_OF_FORGETFULNESS_REWARD = key("magic_items/tincture_of_forgetfulness_reward");

    private final HolderLookup.Provider registries;

    public IronGenericLoot(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(key("chests/battleground/burial_loot"), chestsBattlegroundBurialLoot());
        output.accept(key("chests/battleground/piglin_camp"), chestsBattlegroundPiglinCamp());
        output.accept(key("chests/catacombs/armory_loot"), chestsCatacombsArmoryLoot());
        output.accept(key("chests/catacombs/coffin_loot"), chestsCatacombsCoffinLoot());
        output.accept(key("chests/catacombs/dead_king_vault"), chestsCatacombsDeadKingVault());
        output.accept(key("chests/catacombs/hidden_trough_treasure"), chestsCatacombsHiddenTroughTreasure());
        output.accept(key("chests/catacombs/pot"), chestsCatacombsPot());
        output.accept(key("chests/catacombs/wall_loot"), chestsCatacombsWallLoot());
        output.accept(key("chests/citadel/citadel_bookshelf"), chestsCitadelCitadelBookshelf());
        output.accept(CITADEL_TOMES, chestsCitadelCitadelTomes());
        output.accept(key("chests/citadel/citadel_vault"), chestsCitadelCitadelVault());
        output.accept(key("chests/citadel/rampart_chest"), chestsCitadelRampartChest());
        output.accept(key("chests/citadel/rampart_supplies"), chestsCitadelRampartSupplies());
        output.accept(key("chests/citadel/spawner_reward"), chestsCitadelSpawnerReward());
        output.accept(key("chests/evoker_fort/guard_tower"), chestsEvokerFortGuardTower());
        output.accept(key("chests/filler_storage_loot"), chestsFillerStorageLoot());
        output.accept(key("chests/generic_magic_treasure"), chestsGenericMagicTreasure());
        output.accept(key("chests/ice_spider_den/pot"), chestsIceSpiderDenPot());
        output.accept(key("chests/mountain_tower/ice_barrel"), chestsMountainTowerIceBarrel());
        output.accept(key("chests/priest_house"), chestsPriestHouse());
        output.accept(key("chests/pyromancer_tower/burnt_chest"), chestsPyromancerTowerBurntChest());
        output.accept(key("chests/pyromancer_tower/fire_ale_cask"), chestsPyromancerTowerFireAleCask());
        output.accept(key("chests/pyromancer_tower/fire_ale_trove"), chestsPyromancerTowerFireAleTrove());
        output.accept(key("chests/pyromancer_tower/old_cask"), chestsPyromancerTowerOldCask());
        output.accept(key("chests/pyromancer_tower/pot"), chestsPyromancerTowerPot());
        output.accept(key("chests/pyromancer_tower/pyromancer_basic_storage"), chestsPyromancerTowerPyromancerBasicStorage());
        output.accept(key("chests/wheat"), chestsWheat());
        output.accept(ADDITIONAL_BLAZE_LOOT, entitiesAdditionalBlazeLoot());
        output.accept(ADDITIONAL_DRAGON_LOOT, entitiesAdditionalDragonLoot());
        output.accept(ADDITIONAL_EVOKER_LOOT, entitiesAdditionalEvokerLoot());
        output.accept(ADDITIONAL_HOGLIN_LOOT, entitiesAdditionalHoglinLoot());
        output.accept(ADDITIONAL_STRAY_LOOT, entitiesAdditionalStrayLoot());
        output.accept(ALL_FOCUSES, magicItemsAllFocuses());
        output.accept(BASIC_CURIOS, magicItemsBasicCurios());
        output.accept(DECENT_INK, magicItemsDecentInk());
        output.accept(GOOD_INK, magicItemsGoodInk());
        output.accept(GREAT_INK, magicItemsGreatInk());
        output.accept(POOR_INK, magicItemsPoorInk());
        output.accept(RANDOM_ELIXIR, magicItemsRandomElixir());
        output.accept(RANDOM_POTION, magicItemsRandomPotion());
        output.accept(RANDOM_POTION_OR_ELIXIR, magicItemsRandomPotionOrElixir());
        output.accept(REWARD_INK, magicItemsRewardInk());
        output.accept(key("magic_items/scroll_pouch"), magicItemsScrollPouch());
        output.accept(TINCTURE_OF_FORGETFULNESS_REWARD, magicItemsTinctureOfForgetfulnessReward());
        output.accept(key("spawners/ancient_battleground/ominous_projectiles"), spawnersAncientBattlegroundOminousProjectiles());
        output.accept(key("spawners/catacombs/ominous_zombie_spawner"), spawnersCatacombsOminousZombieSpawner());
        output.accept(key("spawners/catacombs/regular_zombie_spawner"), spawnersCatacombsRegularZombieSpawner());
        output.accept(key("test/ring_gen"), testRingGen());
        output.accept(key("test/ring_gen_all_schools"), testRingGenAllSchools());
        output.accept(key("test/scroll_gen"), testScrollGen());
        output.accept(key("test/scroll_gen_fire"), testScrollGenFire());
        output.accept(key("test/scroll_gen_force_eldritch"), testScrollGenForceEldritch());
        output.accept(key("test/scroll_gen_magic_missile"), testScrollGenMagicMissile());
        output.accept(key("test/scroll_gen_notforce_eldritch"), testScrollGenNotforceEldritch());
    }

    private LootTable.Builder chestsBattlegroundBurialLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(Items.BONE).setWeight(5))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(5))
                        .add(LootItem.lootTableItem(Items.FLINT).setWeight(5).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.NETHER_BRICK).setWeight(4).apply(count(4, 9)))
                        .add(LootItem.lootTableItem(Items.GUNPOWDER).setWeight(6).apply(count(3, 5)))
                        .add(LootItem.lootTableItem(Items.WITHER_ROSE).setWeight(3)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.CINDER_ESSENCE.get()).apply(count(0, 1))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.WITHER_SKELETON_SKULL))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .setWeight(2)
                                      .apply(SetPotionFunction.setPotion(Potions.HEALING)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      
                                      .apply(SetPotionFunction.setPotion(Potions.STRONG_HEALING)))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(3))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(5).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT).setWeight(5).apply(count(3, 12))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.DIAMOND_SWORD)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.5f, 1), new SpellFilter()))
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(20, 39))))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.5f, 1), new SpellFilter()))
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(20, 39))))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SWORD)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.5f, 1), new SpellFilter()))
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(20, 39))))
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

    private LootTable.Builder chestsBattlegroundPiglinCamp() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootItem.lootTableItem(Items.PORKCHOP).setWeight(5).apply(count(4, 12)))
                        .add(LootItem.lootTableItem(Items.CRIMSON_FUNGUS).setWeight(5).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.FLINT).setWeight(5).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.NETHER_BRICK).setWeight(4).apply(count(4, 9)))
                        .add(LootItem.lootTableItem(Items.GUNPOWDER).setWeight(6).apply(count(3, 5)))
                        .add(LootItem.lootTableItem(Items.SOUL_SOIL).setWeight(3).apply(count(8, 22))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(Items.GOLD_NUGGET).apply(count(4, 12)))
                        .add(LootItem.lootTableItem(Items.IRON_NUGGET).apply(count(4, 12))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(LootItem.lootTableItem(Items.GOLDEN_SHOVEL))
                        .add(LootItem.lootTableItem(Items.GOLDEN_PICKAXE)));
    }

    private LootTable.Builder chestsCatacombsArmoryLoot() {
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
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.ARROW).apply(count(0, 32))));
    }

    private LootTable.Builder chestsCatacombsCoffinLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(5))
                        .add(LootItem.lootTableItem(Items.BONE).setWeight(5).apply(count(3, 5)))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(5))
                        .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(3).apply(count(2, 5)))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(1, 3))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(scroll(0, 0.5f)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(5, 16))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(Items.DIAMOND_SWORD)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.2f, 0.75f), new SpellFilter()))
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(20, 39))))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD)
                                      .setWeight(2)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.2f, 0.75f), new SpellFilter()))
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(20, 39))))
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

    private LootTable.Builder chestsCatacombsDeadKingVault() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(NestedLootTable.lootTableReference(BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.5f))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootItem.lootTableItem(Items.GOLD_INGOT).apply(count(2, 5)))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(ItemRegistry.MAGIC_CLOTH.get()).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_INGOT.get()).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(1, 6))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(3))
                        .add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0.5f, 1))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(NestedLootTable.lootTableReference(REWARD_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(ItemRegistry.BLOOD_VIAL.get()).apply(count(1, 4))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.DEAD_KING_PHYLACTERY_SHARD.get()).apply(count(1, 3))));
    }

    private LootTable.Builder chestsCatacombsHiddenTroughTreasure() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0.3f, 1).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(12))
                        .add(LootItem.lootTableItem(Items.WHEAT).setWeight(5).apply(count(1, 4)))
                        .add(LootItem.lootTableItem(Items.HAY_BLOCK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(5).apply(count(1, 4)))
                        .add(LootItem.lootTableItem(Items.DIAMOND)));
    }

    private LootTable.Builder chestsCatacombsPot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(9))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(4).apply(count(1, 5)))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(3)
                                      .apply(count(2, 7)))
                        .add(LootItem.lootTableItem(Items.BONE).setWeight(4).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(4).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(ItemRegistry.MUSIC_DISC_DEAD_KING_LULLABY.get()))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.SKELETON_SKULL)));
    }

    private LootTable.Builder chestsCatacombsWallLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(0, 4))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(scroll(0.15f, 0.65f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(2))
                        .add(NestedLootTable.lootTableReference(BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT).apply(count(1, 4)))
                        .add(LootItem.lootTableItem(Items.ROTTEN_FLESH).setWeight(2).apply(count(1, 8)))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(2).apply(count(1, 4)))
                        .add(LootItem.lootTableItem(Items.BONE).setWeight(2).apply(count(2, 5)))
                        .add(LootItem.lootTableItem(Items.CHAIN).apply(count(1, 5))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(LootItem.lootTableItem(Items.SKELETON_SKULL)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(LootItem.lootTableItem(ItemRegistry.ROTTEN_SPELL_BOOK.get()))
                        .add(LootItem.lootTableItem(Items.DIAMOND_SWORD)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.2f, 0.75f), new SpellFilter()))
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(1, 10))))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD)
                                      .setWeight(2)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.2f, 0.75f), new SpellFilter()))
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(1, 10))))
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

    private LootTable.Builder chestsCitadelCitadelBookshelf() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.PAPER).apply(count(8, 16))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())
                                      .apply(SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(5, 0.05f)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.CHAINED_BOOK.get())
                                      .apply(SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(2, 0.15f)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.01f))
                        .add(LootItem.lootTableItem(ItemRegistry.RUINED_BOOK.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.2f))
                        .add(LootItem.lootTableItem(ItemRegistry.FLAME_STILL_BURNS_FRAGMENT.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.FURLED_MAP.get())
                                      .apply(FurledMapLootFunction.builder(IronStructures.ANCIENT_BATTLEGROUND.location().toString(), "item.irons_spellbooks.ancient_battleground_map", Optional.of("minecraft:the_nether")))))
                .withPool(LootPool.lootPool()
                        .setRolls(BinomialDistributionGenerator.binomial(3, 0.25f))
                        .add(scroll(0, 1))
                        .add(scroll(0, 1, new SpellFilter(SchoolRegistry.FIRE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.BOOK)
                                      .apply(SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(8, 0.25f)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.5f))
                        .add(NestedLootTable.lootTableReference(CITADEL_TOMES)));
    }

    private LootTable.Builder chestsCitadelCitadelTomes() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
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

    private LootTable.Builder chestsCitadelCitadelVault() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())
                                      .apply(SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(4, 0.25f)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.4f))
                        .add(LootItem.lootTableItem(ItemRegistry.FLAME_STILL_BURNS_FRAGMENT.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.PYRIUM_INGOT.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(5, 16))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(2, 4))
                        .add(scroll(0.5f, 1).setWeight(3))
                        .add(scroll(0.5f, 1, new SpellFilter(SchoolRegistry.FIRE.get())).setWeight(3))
                        .add(scroll(0, 0.5f, new SpellFilter(List.of(SpellRegistry.RAISE_HELL_SPELL.get())))
                                      .setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(4)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.5f))
                        .add(NestedLootTable.lootTableReference(BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(4))
                        .add(NestedLootTable.lootTableReference(REWARD_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(4))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(6).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(ItemRegistry.MITHRIL_SCRAP.get()).setWeight(5).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP).setWeight(3).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.ANCIENT_DEBRIS).setWeight(3).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.NETHERITE_INGOT).setWeight(2))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(8).apply(count(2, 4)))
                        .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(10).apply(count(4, 8))));
    }

    private LootTable.Builder chestsCitadelRampartChest() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(LootItem.lootTableItem(Items.OMINOUS_BOTTLE)
                                      .apply(count(1))
                                      .apply(SetOminousBottleAmplifierFunction.setAmplifier(UniformGenerator.between(0, 4)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.KEEPER_FLAMBERGE.get())
                                      .setWeight(2)
                                      .when(LootItemRandomChanceCondition.randomChance(0.25f))
                                      .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.01f, 0.23f)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.FLINT_AND_STEEL)
                                      .setWeight(2)
                                      .when(LootItemRandomChanceCondition.randomChance(0.55f))
                                      .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.1f, 0.4f)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.LANTERN).apply(count(0, 8))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootItem.lootTableItem(Items.SOUL_SAND).apply(count(4, 8)))
                        .add(LootItem.lootTableItem(Items.BONE).apply(count(4, 8)))
                        .add(LootItem.lootTableItem(Items.FLINT).apply(count(4, 8)))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(2, 5))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(4, 8)))
                        .add(LootItem.lootTableItem(Items.DIAMOND).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.ANCIENT_DEBRIS))
                        .add(EmptyLootItem.emptyItem()))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(4, 8)))
                        .add(LootItem.lootTableItem(Items.DIAMOND).apply(count(1, 2)))
                        .add(EmptyLootItem.emptyItem().setWeight(7))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get()).setWeight(5))
                        .add(scroll(0.2f, 0.5f, new SpellFilter(SchoolRegistry.FIRE.get())).setWeight(13)));
    }

    private LootTable.Builder chestsCitadelRampartSupplies() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.1f))
                        .add(LootItem.lootTableItem(Items.OMINOUS_BOTTLE)
                                      .apply(count(1))
                                      .apply(SetOminousBottleAmplifierFunction.setAmplifier(UniformGenerator.between(0, 4)))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(LootItem.lootTableItem(Items.CROSSBOW)
                                      .setWeight(2)
                                      .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.15f, 0.35f)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.ARROW).apply(count(0, 32))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.LANTERN).apply(count(0, 8))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootItem.lootTableItem(Items.SOUL_SAND).apply(count(4, 8)))
                        .add(LootItem.lootTableItem(Items.BONE).apply(count(4, 8)))
                        .add(LootItem.lootTableItem(Items.FLINT).apply(count(4, 8)))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(2, 5))));
    }

    private LootTable.Builder chestsCitadelSpawnerReward() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.CINDER_ESSENCE.get())));
    }

    private LootTable.Builder chestsEvokerFortGuardTower() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(LootItem.lootTableItem(Items.IRON_AXE))
                        .add(LootItem.lootTableItem(Items.CROSSBOW).setWeight(2)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.ARROW).apply(count(0, 32))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.TORCH).apply(count(0, 8))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GOAT_HORN)
                                      .apply(SetInstrumentFunction.setInstrumentOptions(InstrumentTags.GOAT_HORNS))));
    }

    private LootTable.Builder chestsFillerStorageLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(0, 4))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.02f))
                        .add(scroll(0.3f, 1))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(NestedLootTable.lootTableReference(POOR_INK)))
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

    private LootTable.Builder chestsGenericMagicTreasure() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(3, 13))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(scroll(0, 0.6f)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())
                                      .when(LootItemRandomChanceCondition.randomChance(0.3f))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(NestedLootTable.lootTableReference(ALL_FOCUSES).apply(count(1, 2))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.2f))
                        .add(NestedLootTable.lootTableReference(BASIC_CURIOS)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 4))
                        .add(NestedLootTable.lootTableReference(DECENT_INK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(6))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT).setWeight(8))
                        .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(5).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(3).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(12).apply(count(1, 4))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.4f))
                        .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0, 0.5f), new SpellFilter()))
                        .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(1, 15)))
                        .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.3f, 1)))
                        .add(LootItem.lootTableItem(Items.DIAMOND_SWORD)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.2f, 0.75f), new SpellFilter()))
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 39))))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD)
                                      .setWeight(2)
                                      .apply(RandomizeSpellFunction.builder(UniformGenerator.between(0.2f, 0.75f), new SpellFilter()))
                                      .apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(10, 39))))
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

    private LootTable.Builder chestsIceSpiderDenPot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(6))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(4).apply(count(1, 5)))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(3)
                                      .apply(count(2, 7)))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(4).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get()).setWeight(7))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT)));
    }

    private LootTable.Builder chestsMountainTowerIceBarrel() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0, 0.75f, new SpellFilter(SchoolRegistry.ICE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .setWeight(4)
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.ICE.get()))))
                        .add(LootItem.lootTableItem(ItemRegistry.FROSTWARD_RING.get()))
                        .add(EmptyLootItem.emptyItem().setWeight(2)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(6, 12))
                        .add(LootItem.lootTableItem(Items.SNOWBALL).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.ICE).apply(count(2, 4))));
    }

    private LootTable.Builder chestsPriestHouse() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(Potions.STRONG_HEALING)))
                        .add(LootItem.lootTableItem(Items.POTION).apply(SetPotionFunction.setPotion(Potions.HEALING))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 4))
                        .add(NestedLootTable.lootTableReference(POOR_INK)))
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

    private LootTable.Builder chestsPyromancerTowerBurntChest() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GUNPOWDER).apply(count(7, 16))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.CHARCOAL).apply(count(7, 16))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GHAST_TEAR)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.FIRE.get()))))
                        .add(scroll(0.6f, 1, new SpellFilter(SchoolRegistry.FIRE.get()))));
    }

    private LootTable.Builder chestsPyromancerTowerFireAleCask() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 2))
                        .add(LootItem.lootTableItem(ItemRegistry.FIRE_ALE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(3, 9))
                        .add(LootItem.lootTableItem(Items.GLASS_BOTTLE))
                        .add(LootItem.lootTableItem(Items.POTION).apply(SetPotionFunction.setPotion(Potions.WATER)))
                        .add(LootItem.lootTableItem(Items.PUMPKIN))
                        .add(LootItem.lootTableItem(Items.SUGAR))
                        .add(LootItem.lootTableItem(Items.HONEYCOMB))
                        .add(LootItem.lootTableItem(Items.FERMENTED_SPIDER_EYE))
                        .add(LootItem.lootTableItem(Items.WHEAT))
                        .add(LootItem.lootTableItem(Items.WATER_BUCKET)));
    }

    private LootTable.Builder chestsPyromancerTowerFireAleTrove() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(5, 9))
                        .add(LootItem.lootTableItem(ItemRegistry.FIRE_ALE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GLASS_BOTTLE).apply(count(5, 9))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(8, 17))));
    }

    private LootTable.Builder chestsPyromancerTowerOldCask() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(LootItem.lootTableItem(Items.HONEYCOMB).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.FERMENTED_SPIDER_EYE))
                        .add(LootItem.lootTableItem(Items.WHEAT).apply(count(3, 8)))
                        .add(LootItem.lootTableItem(Items.SUGAR).apply(count(2, 4)))
                        .add(LootItem.lootTableItem(Items.BEETROOT_SEEDS).apply(count(2, 4))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.GLASS_BOTTLE).apply(count(8, 24))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .when(LootItemRandomChanceCondition.randomChance(0.2f))
                                      .apply(SetPotionFunction.setPotion(Potions.WATER))));
    }

    private LootTable.Builder chestsPyromancerTowerPot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(6))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(4).apply(count(1, 5)))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .setWeight(3)
                                      .apply(count(2, 7)))
                        .add(LootItem.lootTableItem(Items.CHARCOAL).setWeight(4).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(2).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(ItemRegistry.FIRE_ALE.get()).setWeight(7))
                        .add(LootItem.lootTableItem(Items.GOLD_INGOT))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT)));
    }

    private LootTable.Builder chestsPyromancerTowerPyromancerBasicStorage() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.4f))
                        .add(scroll(0, 0.4f, new SpellFilter(SchoolRegistry.FIRE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.1f))
                        .add(LootItem.lootTableItem(ItemRegistry.MAGIC_CLOTH.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0, 3))
                        .add(NestedLootTable.lootTableReference(POOR_INK))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(0, 4)))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(2).apply(count(1, 2)))
                        .add(LootItem.lootTableItem(Items.PAPER).setWeight(5).apply(count(1, 3)))
                        .add(LootItem.lootTableItem(Items.COBWEB).setWeight(8).apply(count(1, 4)))
                        .add(EmptyLootItem.emptyItem().setWeight(6))
                        .add(LootItem.lootTableItem(Items.CANDLE).setWeight(6).apply(count(2, 4))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.075f))
                        .add(NestedLootTable.lootTableReference(BASIC_CURIOS)));
    }

    private LootTable.Builder chestsWheat() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(LootItem.lootTableItem(Items.PUMPKIN)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(12))
                        .add(LootItem.lootTableItem(Items.WHEAT).setWeight(5).apply(count(1, 4)))
                        .add(LootItem.lootTableItem(Items.HAY_BLOCK)));
    }

    private LootTable.Builder entitiesAdditionalBlazeLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(lootingChance(registries, 0.01f, 0.01f, 0.01f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLAZE_SPELL_BOOK.get())));
    }

    private LootTable.Builder entitiesAdditionalDragonLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.DRAGONSKIN.get())
                                      .apply(count(6, 10))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 2)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(28, 45))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 3)))));
    }

    private LootTable.Builder entitiesAdditionalEvokerLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(lootingChance(registries, 0.01f, 0.02f, 0.01f))
                        .add(LootItem.lootTableItem(ItemRegistry.EVOKER_SPELL_BOOK.get())));
    }

    private LootTable.Builder entitiesAdditionalHoglinLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.HOGSKIN.get())
                                      .apply(count(0, 1))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 2)))));
    }

    private LootTable.Builder entitiesAdditionalStrayLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get())
                                      .apply(count(0, 3))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))));
    }

    private LootTable.Builder magicItemsAllFocuses() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(TagEntry.expandTag(ModTags.LOOTABLE_FOCUS)));
    }

    private LootTable.Builder magicItemsBasicCurios() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.SILVER_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.COOLDOWN_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.HEAVY_CHAIN.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.EMERALD_STONEPLATE_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.FIREWARD_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.FROSTWARD_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.CAST_TIME_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.CONJURERS_TALISMAN.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.POISONWARD_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.CONCENTRATION_AMULET.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.INVISIBILITY_RING.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.TELEPORTATION_AMULET.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter()))));
    }

    private LootTable.Builder magicItemsDecentInk() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_COMMON.get()).setWeight(20))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_UNCOMMON.get()).setWeight(27))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_RARE.get()).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_EPIC.get())));
    }

    private LootTable.Builder magicItemsGoodInk() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_COMMON.get()).setWeight(12))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_UNCOMMON.get()).setWeight(20))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_RARE.get()).setWeight(6))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_EPIC.get()).setWeight(3)));
    }

    private LootTable.Builder magicItemsGreatInk() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_UNCOMMON.get()).setWeight(5))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_RARE.get()).setWeight(17))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_EPIC.get()).setWeight(23))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_LEGENDARY.get()).setWeight(10)));
    }

    private LootTable.Builder magicItemsPoorInk() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_COMMON.get()).setWeight(39))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_UNCOMMON.get()).setWeight(10))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_RARE.get())));
    }

    private LootTable.Builder magicItemsRandomElixir() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.EVASION_ELIXIR.get()).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.OAKSKIN_ELIXIR.get()).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.INVISIBILITY_ELIXIR.get()).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.GREATER_EVASION_ELIXIR.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.GREATER_OAKSKIN_ELIXIR.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.GREATER_INVISIBILITY_ELIXIR.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.GREATER_HEALING_POTION.get())));
    }

    private LootTable.Builder magicItemsRandomPotion() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(Potions.FIRE_RESISTANCE)))
                        .add(LootItem.lootTableItem(Items.POTION).apply(SetPotionFunction.setPotion(Potions.HEALING)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(Potions.STRONG_HEALING)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(Potions.WEAKNESS)))
                        .add(LootItem.lootTableItem(Items.POTION).apply(SetPotionFunction.setPotion(Potions.LEAPING)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(Potions.SWIFTNESS)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(Potions.LONG_SWIFTNESS)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(Potions.STRENGTH)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(Potions.REGENERATION)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_ONE)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_TWO))));
    }

    private LootTable.Builder magicItemsRandomPotionOrElixir() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(NestedLootTable.lootTableReference(RANDOM_POTION).setWeight(2))
                        .add(NestedLootTable.lootTableReference(RANDOM_ELIXIR)));
    }

    private LootTable.Builder magicItemsRewardInk() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_RARE.get()).setWeight(10))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_EPIC.get()).setWeight(15))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_LEGENDARY.get()).setWeight(15)));
    }

    private LootTable.Builder magicItemsScrollPouch() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(scroll(0, 1)));
    }

    private LootTable.Builder magicItemsTinctureOfForgetfulnessReward() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)).setLimit(2))
                        .add(LootItem.lootTableItem(ItemRegistry.TINCTURE_OF_FORGETFULNESS.get())));
    }

    private LootTable.Builder spawnersAncientBattlegroundOminousProjectiles() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.FIRE_CHARGE)));
    }

    private LootTable.Builder spawnersCatacombsOminousZombieSpawner() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem())
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_THREE)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_TWO)))
                        .add(LootItem.lootTableItem(Items.TIPPED_ARROW)
                                      .apply(count(2, 5))
                                      .apply(SetPotionFunction.setPotion(Potions.HEALING))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(Items.BONE).setWeight(5))
                        .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(3).apply(count(2, 5)))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(1, 3))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(EmptyLootItem.emptyItem().setWeight(2))
                        .add(scroll(0.2f, 0.8f)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(1, 16)))
                        .add(NestedLootTable.lootTableReference(GOOD_INK).apply(count(1, 2)))
                        .add(NestedLootTable.lootTableReference(RANDOM_POTION_OR_ELIXIR))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.DEAD_KING_PHYLACTERY_SHARD.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(LootItem.lootTableItem(Items.OMINOUS_BOTTLE)
                                      .apply(count(1))
                                      .apply(SetOminousBottleAmplifierFunction.setAmplifier(UniformGenerator.between(0, 4)))));
    }

    private LootTable.Builder spawnersCatacombsRegularZombieSpawner() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem())
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_ONE)))
                        .add(LootItem.lootTableItem(Items.POTION)
                                      .apply(SetPotionFunction.setPotion(PotionRegistry.INSTANT_MANA_TWO)))
                        .add(LootItem.lootTableItem(Items.TIPPED_ARROW)
                                      .apply(count(2, 5))
                                      .apply(SetPotionFunction.setPotion(Potions.HEALING))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(5))
                        .add(EmptyLootItem.emptyItem().setWeight(3))
                        .add(LootItem.lootTableItem(Items.BONE).setWeight(5))
                        .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(3).apply(count(2, 5)))
                        .add(LootItem.lootTableItem(Items.DIAMOND))
                        .add(LootItem.lootTableItem(Items.EMERALD).apply(count(1, 3))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem().setWeight(2))
                        .add(scroll(0, 0.5f)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(EmptyLootItem.emptyItem())
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(1, 16))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(LootItem.lootTableItem(ItemRegistry.DEAD_KING_PHYLACTERY_SHARD.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(LootItem.lootTableItem(Items.OMINOUS_BOTTLE)
                                      .apply(count(1))
                                      .apply(SetOminousBottleAmplifierFunction.setAmplifier(UniformGenerator.between(0, 4)))));
    }

    private LootTable.Builder testRingGen() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter()))));
    }

    private LootTable.Builder testRingGenAllSchools() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.FIRE.get())))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.ICE.get())))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.LIGHTNING.get())))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.HOLY.get())))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.ENDER.get())))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.BLOOD.get())))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.EVOCATION.get())))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.NATURE.get())))));
    }

    private LootTable.Builder testScrollGen() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0, 1)));
    }

    private LootTable.Builder testScrollGenFire() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0, 1, new SpellFilter(SchoolRegistry.FIRE.get()))));
    }

    private LootTable.Builder testScrollGenForceEldritch() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0, 1, new SpellFilter(true, SchoolRegistry.ELDRITCH.get()))));
    }

    private LootTable.Builder testScrollGenMagicMissile() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0, 1, new SpellFilter(List.of(SpellRegistry.MAGIC_MISSILE_SPELL.get(), SpellRegistry.FIREBOLT_SPELL.get())))));
    }

    private LootTable.Builder testScrollGenNotforceEldritch() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0, 1, new SpellFilter(SchoolRegistry.ELDRITCH.get()))));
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
