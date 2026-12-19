package io.redspace.ironsspellbooks.datagen.loot;

import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.functions.LootingEnchantFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithLootingCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.function.BiConsumer;

import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.count;
import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.key;
import static io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders.scroll;

public class IronEntityLoot implements LootTableSubProvider {
    @Override
    public void generate(BiConsumer<ResourceLocation, LootTable.Builder> output) {
        output.accept(key("entities/apothecarist"), mageDrops(SchoolRegistry.NATURE.get()));
        output.accept(key("entities/archevoker"), archevoker());
        output.accept(key("entities/citadel_keeper"), citadelKeeper());
        output.accept(key("entities/cryomancer"), mageDrops(SchoolRegistry.ICE.get()));
        output.accept(key("entities/cultist"), mageDrops(SchoolRegistry.BLOOD.get()));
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
        output.accept(key("entities/priest"), mageDrops(SchoolRegistry.HOLY.get()));
        output.accept(key("entities/pyromancer"), mageDrops(SchoolRegistry.FIRE.get()));
    }

    private static LootTable.Builder mageDrops(SchoolType school) {
        return LootTable.lootTable()
                .withPool(mageEssence())
                .withPool(mageScroll(school))
                .withPool(goodInk());
    }

    private static LootTable.Builder archevoker() {
        return LootTable.lootTable()
                .withPool(mageEssence())
                .withPool(mageScroll(SchoolRegistry.EVOCATION.get()))
                .withPool(LootPool.lootPool()
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceCondition.randomChance(0.5f))
                        .add(LootItem.lootTableItem(ItemRegistry.EVOCATION_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .add(LootTableReference.lootTableReference(IronGenericLoot.ADDITIONAL_EVOKER_LOOT)))
                .withPool(goodInk());
    }

    private static LootPool.Builder mageEssence() {
        return LootPool.lootPool()
                .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                              .apply(count(0, 8))
                              .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1))));
    }

    private static LootPool.Builder mageScroll(SchoolType school) {
        return LootPool.lootPool()
                .add(scroll(0.25f, 0.85f, new SpellFilter(school)));
    }

    private static LootPool.Builder goodInk() {
        return LootPool.lootPool()
                .setRolls(UniformGenerator.between(1, 3))
                .add(LootTableReference.lootTableReference(IronGenericLoot.GOOD_INK));
    }

    private static LootTable.Builder citadelKeeper() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .add(LootItem.lootTableItem(ItemRegistry.CINDER_ESSENCE.get())))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP)
                                      .when(LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(0.25f, 0.05f))
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())));
    }

    private static LootTable.Builder deadKing() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(28, 45))
                                      .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(2, 6)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(scroll(0.5f, 1))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(3))
                        .add(LootTableReference.lootTableReference(IronGenericLoot.REWARD_INK)))
                .withPool(LootPool.lootPool()
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(0.5f, 0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.BLOOD_STAFF.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.NECRONOMICON.get())));
    }

    private static LootTable.Builder deadKingOminous() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(0.5f, 0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.WICKED_BONE_RING.get())))
                .withPool(LootPool.lootPool()
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(0.7f, 0.05f))
                        .add(scroll(0, 0.5f, new SpellFilter(List.of(SpellRegistry.FANG_SWIRL_SPELL.get())))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(28, 45))
                                      .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(1, 3)))))
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1, 2))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())));
    }

    private static LootTable.Builder deadKingPerPlayer() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.BONE_KEY.get())));
    }

    private static LootTable.Builder deadKingPerPlayerOminous() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootTableReference.lootTableReference(IronGenericLoot.TINCTURE_OF_FORGETFULNESS_REWARD)));
    }

    private static LootTable.Builder fireBoss() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.DIVINE_SOULSHARD.get())
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())))
                .withPool(LootPool.lootPool()
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(0.55f, 0.05f))
                        .add(LootItem.lootTableItem(ItemRegistry.DECREPIT_SCYTHE.get()))
                        .add(LootItem.lootTableItem(ItemRegistry.SIGNET_OF_THE_BETRAYER.get())))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(2))
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(28, 45))
                                      .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(2, 6)))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.CINDER_ESSENCE.get())
                                      .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(8, 16)))));
    }

    private static LootTable.Builder fireBossOminous() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(4))
                        .add(LootItem.lootTableItem(ItemRegistry.BLANK_RUNE.get())
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())));
    }

    private static LootTable.Builder fireBossPerPlayer() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.DECREPIT_KEY.get())));
    }

    private static LootTable.Builder fireBossPerPlayerOminous() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootTableReference.lootTableReference(IronGenericLoot.TINCTURE_OF_FORGETFULNESS_REWARD)));
    }

    private static LootTable.Builder iceSpider() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(4, 16))
                                      .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 2)))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.STRING)
                                      .apply(count(2, 5))
                                      .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.ICY_FANG.get())
                                      .when(LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(0.4f, 0.05f))
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())));
    }

    private static LootTable.Builder necromancer() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ItemRegistry.ARCANE_ESSENCE.get())
                                      .apply(count(0, 4))
                                      .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1)))))
                .withPool(LootPool.lootPool()
                        .add(scroll(0, 0.3f)
                                      .when(LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(0.25f, 0.05f))
                                      .when(LootItemKilledByPlayerCondition.killedByPlayer())));
    }

}
