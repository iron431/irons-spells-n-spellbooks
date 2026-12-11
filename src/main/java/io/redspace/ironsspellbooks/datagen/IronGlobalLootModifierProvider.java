package io.redspace.ironsspellbooks.datagen;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.loot.AppendLootModifier;
import io.redspace.ironsspellbooks.loot.ReplaceLootModifier;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootContext;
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
        add("entity_drops/stray_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        entity(EntityType.STRAY)
                },
                "irons_spellbooks:entities/additional_stray_loot"
        ));
        add("entity_drops/hoglin_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        entity(EntityType.HOGLIN)
                },
                "irons_spellbooks:entities/additional_hoglin_loot"
        ));
        add("entity_drops/evoker_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        entity(EntityType.EVOKER)
                },
                IronGenericLoot.ADDITIONAL_EVOKER_LOOT.location().toString()
        ));
        add("entity_drops/blaze_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        entity(EntityType.BLAZE)
                },
                "irons_spellbooks:entities/additional_blaze_loot"
        ));
        add("entity_drops/ender_dragon_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        entity(EntityType.ENDER_DRAGON)
                },
                "irons_spellbooks:entities/additional_dragon_loot"
        ));
        add("chest_loot/end_city_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        anyOfLootTables(
                            "minecraft:chests/end_city_treasure"
                        )
                },
                "irons_spellbooks:chests/additional_end_city_loot"
        ));
        add("chest_loot/stronghold_library_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        anyOfLootTables(
                            "minecraft:chests/stronghold_library"
                        )
                },
                "irons_spellbooks:chests/additional_library_loot"
        ));
        add("chest_loot/ancient_city_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        anyOfLootTables(
                            "minecraft:chests/ancient_city"
                        )
                },
                "irons_spellbooks:chests/additional_ancient_city_loot"
        ));
        add("chest_loot/nether_loot_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        anyOfLootTables(
                            "minecraft:chests/nether_bridge",
                            "minecraft:chests/bastion_treasure",
                            "minecraft:chests/bastion_bridge",
                            "minecraft:chests/bastion_other"
                        )
                },
                "irons_spellbooks:chests/additional_nether_loot"
        ));
        add("chest_loot/vanilla_generic_loot_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        anyOfLootTables(
                            "minecraft:chests/buried_treasure",
                            "minecraft:chests/desert_pyramid",
                            "minecraft:chests/jungle_temple",
                            "minecraft:chests/pillager_outpost",
                            "minecraft:chests/shipwreck_map",
                            "minecraft:chests/simple_dungeon",
                            "minecraft:chests/stronghold_crossing",
                            "minecraft:chests/stronghold_corridor",
                            "minecraft:chests/underwater_ruin_big",
                            "minecraft:chests/underwater_ruin_small",
                            "minecraft:chests/woodland_mansion",
                            "minecraft:chests/village/village_cartographer",
                            "minecraft:chests/village/village_temple",
                            "minecraft:chests/ruined_portal",
                            "minecraft:chests/abandoned_mineshaft"
                        )
                },
                "irons_spellbooks:chests/additional_generic_loot"
        ));
        add("chest_loot/compat_generic_loot_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        anyOfLootTables(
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
                        )
                },
                "irons_spellbooks:chests/additional_generic_loot"
        ));
        add("chest_loot/compat_good_loot_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        anyOfLootTables(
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
                        )
                },
                "irons_spellbooks:chests/additional_good_loot"
        ));
        add("chest_loot/compat_treasure_loot_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        anyOfLootTables(
                            "betterdeserttemples:chests/pharaoh_hidden",
                            "betterfortresses:chests/worship"
                        )
                },
                "irons_spellbooks:chests/additional_treasure_loot"
        ));
        add("trial_chamber_modifiers/pot_modifier", new ReplaceLootModifier(
                new LootItemCondition[]{
                        lootTable("minecraft:pots/trial_chambers/corridor")
                },
                "irons_spellbooks:chests/trial_chambers/pot_replacement",
                0.15
        ));
        add("trial_chamber_modifiers/generic_chest_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        anyOfLootTables(
                            "minecraft:chests/trial_chambers/corridor",
                            "minecraft:chests/trial_chambers/entrance",
                            "minecraft:chests/trial_chambers/intersection",
                            "minecraft:chests/trial_chambers/intersection_barrel"
                        )
                },
                "irons_spellbooks:chests/trial_chambers/additional_trial_chest_loot"
        ));
        add("trial_chamber_modifiers/ominous_vault_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        lootTable("minecraft:chests/trial_chambers/reward_ominous")
                },
                "irons_spellbooks:chests/trial_chambers/additional_ominous_vault_loot"
        ));
        add("trial_chamber_modifiers/regular_vault_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        lootTable("minecraft:chests/trial_chambers/reward")
                },
                "irons_spellbooks:chests/trial_chambers/additional_regular_vault_loot"
        ));
        add("trial_chamber_modifiers/regular_spawner_consumable_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        lootTable("minecraft:spawners/trial_chamber/consumables")
                },
                "irons_spellbooks:chests/trial_chambers/additional_regular_spawner_consumable_loot"
        ));
        add("trial_chamber_modifiers/ominous_spawner_consumable_modifier", new AppendLootModifier(
                new LootItemCondition[]{
                        lootTable("minecraft:spawners/ominous/trial_chamber/consumables")
                },
                "irons_spellbooks:chests/trial_chambers/additional_ominous_spawner_consumable_loot"
        ));
    }

    private static LootItemCondition lootTable(String id) {
        return LootTableIdCondition.builder(ResourceLocation.parse(id)).build();
    }

    private static LootItemCondition anyOfLootTables(String... ids) {
        var builder = AnyOfCondition.anyOf();
        for (String id : ids) {
            builder.or(LootTableIdCondition.builder(ResourceLocation.parse(id)));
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
