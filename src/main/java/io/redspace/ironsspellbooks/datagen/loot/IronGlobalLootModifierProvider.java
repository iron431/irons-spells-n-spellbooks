package io.redspace.ironsspellbooks.datagen.loot;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.loot.AppendLootModifier;
import io.redspace.ironsspellbooks.loot.ReplaceLootModifier;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.concurrent.CompletableFuture;

public class IronGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public IronGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, IronsSpellbooks.MODID);
    }

    @Override
    protected void start() {
        append("entity_drops/stray_modifier", IronGenericLoot.ADDITIONAL_STRAY_LOOT, entity(EntityType.STRAY));
        append("entity_drops/hoglin_modifier", IronGenericLoot.ADDITIONAL_HOGLIN_LOOT, entity(EntityType.HOGLIN));
        append("entity_drops/evoker_modifier", IronGenericLoot.ADDITIONAL_EVOKER_LOOT, entity(EntityType.EVOKER));
        append("entity_drops/blaze_modifier", IronGenericLoot.ADDITIONAL_BLAZE_LOOT, entity(EntityType.BLAZE));
        append("entity_drops/ender_dragon_modifier", IronGenericLoot.ADDITIONAL_DRAGON_LOOT, entity(EntityType.ENDER_DRAGON));
        append("chest_loot/end_city_modifier", IronChestLoot.ADDITIONAL_END_CITY_LOOT,
                anyOfLootTables(BuiltInLootTables.END_CITY_TREASURE));
        append("chest_loot/stronghold_library_modifier", IronChestLoot.ADDITIONAL_LIBRARY_LOOT,
                anyOfLootTables(BuiltInLootTables.STRONGHOLD_LIBRARY));
        append("chest_loot/ancient_city_modifier", IronChestLoot.ADDITIONAL_ANCIENT_CITY_LOOT,
                anyOfLootTables(BuiltInLootTables.ANCIENT_CITY));
        append("chest_loot/nether_loot_modifier", IronChestLoot.ADDITIONAL_NETHER_LOOT, anyOfLootTables(
                BuiltInLootTables.NETHER_BRIDGE,
                BuiltInLootTables.BASTION_TREASURE,
                BuiltInLootTables.BASTION_BRIDGE,
                BuiltInLootTables.BASTION_OTHER
        ));
        append("chest_loot/vanilla_generic_loot_modifier", IronChestLoot.ADDITIONAL_GENERIC_LOOT, anyOfLootTables(
                BuiltInLootTables.BURIED_TREASURE,
                BuiltInLootTables.DESERT_PYRAMID,
                BuiltInLootTables.JUNGLE_TEMPLE,
                BuiltInLootTables.PILLAGER_OUTPOST,
                BuiltInLootTables.SHIPWRECK_MAP,
                BuiltInLootTables.SIMPLE_DUNGEON,
                BuiltInLootTables.STRONGHOLD_CROSSING,
                BuiltInLootTables.STRONGHOLD_CORRIDOR,
                BuiltInLootTables.UNDERWATER_RUIN_BIG,
                BuiltInLootTables.UNDERWATER_RUIN_SMALL,
                BuiltInLootTables.WOODLAND_MANSION,
                BuiltInLootTables.VILLAGE_CARTOGRAPHER,
                BuiltInLootTables.VILLAGE_TEMPLE,
                BuiltInLootTables.RUINED_PORTAL,
                BuiltInLootTables.ABANDONED_MINESHAFT
        ));
        append("chest_loot/compat_generic_loot_modifier", IronChestLoot.ADDITIONAL_GENERIC_LOOT, anyOfLootTables(
                "betterdungeons:zombie_dungeon/chests/common",
                "betterdungeons:skeleton_dungeon/chests/common",
                "betterdungeons:spider_dungeon/chests/egg_room",
                "betterstrongholds:chests/common",
                "betterstrongholds:chests/grand_library",
                "structory:harvest/graveyard",
                "structory:harvest/graveyard2",
                "structory:harvest/old_manor/common",
                "structory:ruin/swamp/loot",
                "structory:ruin/taiga/illager_low",
                "structory:ruin/taiga/illager_high",
                "structory:harvest/manor2/loot",
                "idas:chests/wizardtower/wizardtower_library",
                "idas:chests/apothecary_abode/apothecary_abode",
                "nova_structures:chests/badland_miner_outpost_towers"
        ));
        append("chest_loot/compat_good_loot_modifier", IronChestLoot.ADDITIONAL_GOOD_LOOT, anyOfLootTables(
                "betterdeserttemples:chests/tomb",
                "betterdeserttemples:chests/storage",
                "betterdeserttemples:chests/library",
                "betterdungeons:zombie_dungeon/chests/tombstone",
                "betterwitchhuts:chests/hut_0",
                "structory:library/high",
                "structory:library/low",
                "structory:ruin/taiga/illager_treasure",
                "idas:chests/wizardtower/wizardtower_top",
                "idas:chests/tinkers_workshop/tinkers_workshop_vault"
        ));
        append("chest_loot/compat_treasure_loot_modifier", IronChestLoot.ADDITIONAL_TREASURE_LOOT, anyOfLootTables(
                "betterdeserttemples:chests/pharaoh_hidden",
                "betterfortresses:chests/worship"
        ));
        replace("trial_chamber_modifiers/pot_modifier", IronChestLoot.TRIAL_CHAMBERS_POT_REPLACEMENT, 0.15,
                lootTable(BuiltInLootTables.TRIAL_CHAMBERS_CORRIDOR_POT));
        append("trial_chamber_modifiers/generic_chest_modifier", IronChestLoot.TRIAL_CHAMBERS_ADDITIONAL_TRIAL_CHEST_LOOT, anyOfLootTables(
                BuiltInLootTables.TRIAL_CHAMBERS_CORRIDOR,
                BuiltInLootTables.TRIAL_CHAMBERS_ENTRANCE,
                BuiltInLootTables.TRIAL_CHAMBERS_INTERSECTION,
                BuiltInLootTables.TRIAL_CHAMBERS_INTERSECTION_BARREL
        ));
        append("trial_chamber_modifiers/ominous_vault_modifier", IronChestLoot.TRIAL_CHAMBERS_ADDITIONAL_OMINOUS_VAULT_LOOT,
                lootTable(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_OMINOUS));
        append("trial_chamber_modifiers/regular_vault_modifier", IronChestLoot.TRIAL_CHAMBERS_ADDITIONAL_REGULAR_VAULT_LOOT,
                lootTable(BuiltInLootTables.TRIAL_CHAMBERS_REWARD));
        append("trial_chamber_modifiers/regular_spawner_consumable_modifier", IronChestLoot.TRIAL_CHAMBERS_ADDITIONAL_REGULAR_SPAWNER_CONSUMABLE_LOOT,
                lootTable(BuiltInLootTables.SPAWNER_TRIAL_CHAMBER_CONSUMABLES));
        append("trial_chamber_modifiers/ominous_spawner_consumable_modifier", IronChestLoot.TRIAL_CHAMBERS_ADDITIONAL_OMINOUS_SPAWNER_CONSUMABLE_LOOT,
                lootTable(BuiltInLootTables.SPAWNER_OMINOUS_TRIAL_CHAMBER_CONSUMABLES));
    }

    private void append(String name, ResourceKey<LootTable> table, LootItemCondition condition) {
        add(name, new AppendLootModifier(new LootItemCondition[]{condition}, table.location().toString()));
    }

    private void replace(String name, ResourceKey<LootTable> table, double chance, LootItemCondition condition) {
        add(name, new ReplaceLootModifier(new LootItemCondition[]{condition}, table.location().toString(), chance));
    }

    private static LootItemCondition lootTable(ResourceKey<LootTable> key) {
        return LootTableIdCondition.builder(key.location()).build();
    }

    private static LootItemCondition anyOfLootTables(String... ids) {
        var builder = AnyOfCondition.anyOf();
        for (String id : ids) {
            builder.or(LootTableIdCondition.builder(ResourceLocation.parse(id)));
        }
        return builder.build();
    }

    @SafeVarargs
    private static LootItemCondition anyOfLootTables(ResourceKey<LootTable>... keys) {
        var builder = AnyOfCondition.anyOf();
        for (var key : keys) {
            builder.or(LootTableIdCondition.builder(key.location()));
        }
        return builder.build();
    }

    private static LootItemCondition entity(EntityType<?> type) {
        return LootItemEntityPropertyCondition.hasProperties(
                LootContext.EntityTarget.THIS,
                EntityPredicate.Builder.entity().of(type)
        ).build();
    }
}
