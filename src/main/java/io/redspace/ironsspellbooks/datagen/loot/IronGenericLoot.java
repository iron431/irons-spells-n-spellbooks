package io.redspace.ironsspellbooks.datagen.loot;

import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.loot.RandomizeRingEnhancementFunction;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.PotionRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetOminousBottleAmplifierFunction;
import net.minecraft.world.level.storage.loot.functions.SetPotionFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.function.BiConsumer;

import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.count;
import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.key;
import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.lootingChance;
import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.scroll;

public class IronGenericLoot implements LootTableSubProvider {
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

    private LootTable.Builder entitiesAdditionalBlazeLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(lootingChance(registries, 0.01f, 0.01f, 0.01f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLAZE_SPELL_BOOK.get())));
    }

    private LootTable.Builder entitiesAdditionalDragonLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.DRAGONSKIN.get())
                                      .apply(count(6, 10))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 2)))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(28, 45))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 3)))));
    }

    private LootTable.Builder entitiesAdditionalEvokerLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(lootingChance(registries, 0.01f, 0.02f, 0.01f))
                        .add(LootItem.lootTableItem(ItemRegistry.EVOKER_SPELL_BOOK.get())));
    }

    private LootTable.Builder entitiesAdditionalHoglinLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.HOGSKIN.get())
                                      .apply(count(0, 1))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 2)))));
    }

    private LootTable.Builder entitiesAdditionalStrayLoot() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.FROZEN_BONE_SHARD.get())
                                      .apply(count(0, 3))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))));
    }

    private LootTable.Builder magicItemsAllFocuses() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(TagEntry.expandTag(ModTags.LOOTABLE_FOCUS)));
    }

    private LootTable.Builder magicItemsBasicCurios() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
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
                        .add(LootItem.lootTableItem(ItemRegistry.INK_COMMON.get()).setWeight(20))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_UNCOMMON.get()).setWeight(27))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_RARE.get()).setWeight(2))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_EPIC.get())));
    }

    private LootTable.Builder magicItemsGoodInk() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.INK_COMMON.get()).setWeight(12))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_UNCOMMON.get()).setWeight(20))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_RARE.get()).setWeight(6))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_EPIC.get()).setWeight(3)));
    }

    private LootTable.Builder magicItemsGreatInk() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.INK_UNCOMMON.get()).setWeight(5))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_RARE.get()).setWeight(17))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_EPIC.get()).setWeight(23))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_LEGENDARY.get()).setWeight(10)));
    }

    private LootTable.Builder magicItemsPoorInk() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.INK_COMMON.get()).setWeight(39))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_UNCOMMON.get()).setWeight(10))
                        .add(LootItem.lootTableItem(ItemRegistry.INK_RARE.get())));
    }

    private LootTable.Builder magicItemsRandomElixir() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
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
                        .add(NestedLootTable.lootTableReference(RANDOM_POTION).setWeight(2))
                        .add(NestedLootTable.lootTableReference(RANDOM_ELIXIR)));
    }

    private LootTable.Builder magicItemsRewardInk() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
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
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)).setLimit(2))
                        .add(LootItem.lootTableItem(ItemRegistry.TINCTURE_OF_FORGETFULNESS.get())));
    }

    private LootTable.Builder spawnersAncientBattlegroundOminousProjectiles() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.FIRE_CHARGE)));
    }

    private LootTable.Builder spawnersCatacombsOminousZombieSpawner() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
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
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(1, 16)))
                        .add(NestedLootTable.lootTableReference(GOOD_INK).apply(count(1, 2)))
                        .add(NestedLootTable.lootTableReference(RANDOM_POTION_OR_ELIXIR))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.DEAD_KING_PHYLACTERY_SHARD.get())))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(LootItem.lootTableItem(Items.OMINOUS_BOTTLE)
                                      .apply(count(1))
                                      .apply(SetOminousBottleAmplifierFunction.setAmplifier(UniformGenerator.between(0, 4)))));
    }

    private LootTable.Builder spawnersCatacombsRegularZombieSpawner() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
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
                        .add(EmptyLootItem.emptyItem().setWeight(2))
                        .add(scroll(0, 0.5f)))
                .withPool(LootPool.lootPool()
                        .add(EmptyLootItem.emptyItem())
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get()).apply(count(1, 16))))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.25f))
                        .add(LootItem.lootTableItem(ItemRegistry.DEAD_KING_PHYLACTERY_SHARD.get())))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(LootItem.lootTableItem(Items.OMINOUS_BOTTLE)
                                      .apply(count(1))
                                      .apply(SetOminousBottleAmplifierFunction.setAmplifier(UniformGenerator.between(0, 4)))));
    }

    private LootTable.Builder testRingGen() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter()))));
    }

    private LootTable.Builder testRingGenAllSchools() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.FIRE.get())))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.ICE.get())))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.LIGHTNING.get())))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.HOLY.get())))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.ENDER.get())))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.BLOOD.get())))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.EVOCATION.get())))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.AFFINITY_RING.get())
                                      .apply(RandomizeRingEnhancementFunction.builder(new SpellFilter(SchoolRegistry.NATURE.get())))));
    }

    private LootTable.Builder testScrollGen() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(scroll(0, 1)));
    }

    private LootTable.Builder testScrollGenFire() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(scroll(0, 1, new SpellFilter(SchoolRegistry.FIRE.get()))));
    }

    private LootTable.Builder testScrollGenForceEldritch() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(scroll(0, 1, new SpellFilter(true, SchoolRegistry.ELDRITCH.get()))));
    }

    private LootTable.Builder testScrollGenMagicMissile() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(scroll(0, 1, new SpellFilter(List.of(SpellRegistry.MAGIC_MISSILE_SPELL.get(), SpellRegistry.FIREBOLT_SPELL.get())))));
    }

    private LootTable.Builder testScrollGenNotforceEldritch() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(scroll(0, 1, new SpellFilter(SchoolRegistry.ELDRITCH.get()))));
    }
}
