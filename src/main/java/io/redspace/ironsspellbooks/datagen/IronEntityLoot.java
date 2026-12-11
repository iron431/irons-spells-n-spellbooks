package io.redspace.ironsspellbooks.datagen;

import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.function.BiConsumer;

import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.count;
import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.key;
import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.lootingChance;
import static io.redspace.ironsspellbooks.datagen.IronLootTableProviders.scroll;

public class IronEntityLoot implements LootTableSubProvider {
    private final HolderLookup.Provider registries;

    public IronEntityLoot(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(key("entities/apothecarist"), apothecarist());
        output.accept(key("entities/archevoker"), archevoker());
        output.accept(key("entities/citadel_keeper"), citadelKeeper());
        output.accept(key("entities/cryomancer"), cryomancer());
        output.accept(key("entities/cultist"), cultist());
        output.accept(key("entities/dead_king"), deadKing());
        output.accept(key("entities/dead_king_ominous"), deadKingOminous());
        output.accept(key("entities/dead_king_per_player"), deadKingPerPlayer());
        output.accept(key("entities/dead_king_per_player_ominous"), deadKingPerPlayerOminous());
        output.accept(key("entities/fire_boss"), fireBoss());
        output.accept(key("entities/fire_boss_ominous"), fireBossOminous());
        output.accept(key("entities/fire_boss_per_player"), fireBossPerPlayer());
        output.accept(key("entities/fire_boss_per_player_ominous"), fireBossPerPlayerOminous());
        output.accept(key("entities/ice_spider"), iceSpider());
        output.accept(key("entities/necromancer"), necromancer());
        output.accept(key("entities/priest"), priest());
        output.accept(key("entities/pyromancer"), pyromancer());
    }

    private LootTable.Builder apothecarist() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(0, 8))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0.25f, 0.85f, new SpellFilter(SchoolRegistry.NATURE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)));
    }

    private LootTable.Builder archevoker() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(0, 8))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0.25f, 0.85f, new SpellFilter(SchoolRegistry.EVOCATION.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceCondition.randomChance(0.5f))
                        .add(LootItem.lootTableItem(ItemRegistry.EVOCATION_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.ADDITIONAL_EVOKER_LOOT)))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)));
    }

    private LootTable.Builder citadelKeeper() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .add(LootItem.lootTableItem(ItemRegistry.CINDER_ESSENCE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP)
                                      .when(lootingChance(registries, 0.125f, 0.15f, 0.05f))
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())));
    }

    private LootTable.Builder cryomancer() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(0, 8))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0.25f, 0.85f, new SpellFilter(SchoolRegistry.ICE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)));
    }

    private LootTable.Builder cultist() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(0, 8))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0.25f, 0.85f, new SpellFilter(SchoolRegistry.BLOOD.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)));
    }

    private LootTable.Builder deadKing() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(28, 45))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(2, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(lootingChance(registries, 0.5f, 0.55f, 0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLOOD_STAFF.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.NECRONOMICON.get())));
    }

    private LootTable.Builder deadKingOminous() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(lootingChance(registries, 0.5f, 0.55f, 0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.WICKED_BONE_RING.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(lootingChance(registries, 0.7f, 0.75f, 0.05f))
                        .add(scroll(0, 0.5f, new SpellFilter(List.of(SpellRegistry.FANG_SWIRL_SPELL.get())))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(28, 45))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(1, 3)))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())));
    }

    private LootTable.Builder deadKingPerPlayer() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.BONE_KEY.get())));
    }

    private LootTable.Builder deadKingPerPlayerOminous() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.TINCTURE_OF_FORGETFULNESS_REWARD)));
    }

    private LootTable.Builder fireBoss() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.DIVINE_SOULSHARD.get())
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(lootingChance(registries, 0.5f, 0.55f, 0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.DECREPIT_SCYTHE.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.SIGNET_OF_THE_BETRAYER.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(28, 45))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(2, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.CINDER_ESSENCE.get()).apply(count(8, 16))));
    }

    private LootTable.Builder fireBossOminous() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(4))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())));
    }

    private LootTable.Builder fireBossPerPlayer() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.DECREPIT_KEY.get())));
    }

    private LootTable.Builder fireBossPerPlayerOminous() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.TINCTURE_OF_FORGETFULNESS_REWARD)));
    }

    private LootTable.Builder iceSpider() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(4, 16))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 2)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.STRING)
                                      .apply(count(2, 5))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ICY_FANG.get())
                                      .when(lootingChance(registries, 0.4f, 0.5f, 0.05f))
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())));
    }

    private LootTable.Builder necromancer() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(0, 4))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0, 0.3f)
                                      .when(lootingChance(registries, 0.25f, 0.3f, 0.05f))
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())));
    }

    private LootTable.Builder priest() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(0, 8))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0.25f, 0.85f, new SpellFilter(SchoolRegistry.HOLY.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)));
    }

    private LootTable.Builder pyromancer() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(0, 8))
                                      .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .add(scroll(0.25f, 0.85f, new SpellFilter(SchoolRegistry.FIRE.get()))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 3))
                        .add(NestedLootTable.lootTableReference(IronGenericLoot.GOOD_INK)));
    }
}
