package io.redspace.ironsspellbooks.datagen.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.worldgen.IndividualTerrainStructurePoolElement;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;

import java.util.List;
import java.util.Optional;

public class IronTemplatePools {
    public static final ResourceKey<StructureTemplatePool> BATTLEGROUND_BRANCH_POOL = key("battleground/branch_pool");
    public static final ResourceKey<StructureTemplatePool> BATTLEGROUND_DECORATION_POOL = key("battleground/decoration_pool");
    public static final ResourceKey<StructureTemplatePool> BATTLEGROUND_START_POOL = key("battleground/start_pool");
    public static final ResourceKey<StructureTemplatePool> CATACOMBS_CATACOMBS_START_POOL = key("catacombs/catacombs_start_pool");
    public static final ResourceKey<StructureTemplatePool> CATACOMBS_FALLBACK_POOL = key("catacombs/fallback_pool");
    public static final ResourceKey<StructureTemplatePool> CATACOMBS_HALLWAY_POOL = key("catacombs/hallway_pool");
    public static final ResourceKey<StructureTemplatePool> CATACOMBS_ROOM_HALF_POOL = key("catacombs/room_half_pool");
    public static final ResourceKey<StructureTemplatePool> CATACOMBS_ROOM_OR_HALLWAY_POOL = key("catacombs/room_or_hallway_pool");
    public static final ResourceKey<StructureTemplatePool> CATACOMBS_THRONE_ARMOR_STAND = key("catacombs/throne_armor_stand");
    public static final ResourceKey<StructureTemplatePool> CATACOMBS_THRONE_ROOM_VAULT = key("catacombs/throne_room_vault");
    public static final ResourceKey<StructureTemplatePool> CITADEL_ARMOR_STANDS = key("citadel/armor_stands");
    public static final ResourceKey<StructureTemplatePool> CITADEL_ENTRANCE_TOWER_POOL = key("citadel/entrance_tower_pool");
    public static final ResourceKey<StructureTemplatePool> CITADEL_RAMPART_ALL = key("citadel/rampart/all");
    public static final ResourceKey<StructureTemplatePool> CITADEL_RAMPART_DECORATION_RAMPART = key("citadel/rampart/decoration_rampart");
    public static final ResourceKey<StructureTemplatePool> CITADEL_RAMPART_DECORATION_TROPHY = key("citadel/rampart/decoration_trophy");
    public static final ResourceKey<StructureTemplatePool> CITADEL_RAMPART_STRAIGHT = key("citadel/rampart/straight");
    public static final ResourceKey<StructureTemplatePool> CITADEL_START_POOL = key("citadel/start_pool");
    public static final ResourceKey<StructureTemplatePool> CITADEL_VAULTS = key("citadel/vaults");
    public static final ResourceKey<StructureTemplatePool> EVOKER_FORT_DECORATION_POOL = key("evoker_fort/decoration_pool");
    public static final ResourceKey<StructureTemplatePool> EVOKER_FORT_HALVES_POOL = key("evoker_fort/halves_pool");
    public static final ResourceKey<StructureTemplatePool> EVOKER_FORT_NORTH_CAMP_POOL = key("evoker_fort/north_camp_pool");
    public static final ResourceKey<StructureTemplatePool> EVOKER_FORT_SOUTH_CAMP_POOL = key("evoker_fort/south_camp_pool");
    public static final ResourceKey<StructureTemplatePool> EVOKER_FORT_START_POOL = key("evoker_fort/start_pool");
    public static final ResourceKey<StructureTemplatePool> EVOKER_FORT_TOWER_POOL = key("evoker_fort/tower_pool");
    public static final ResourceKey<StructureTemplatePool> EVOKER_FORT_VILLAGER_CAGE_POOL = key("evoker_fort/villager_cage_pool");
    public static final ResourceKey<StructureTemplatePool> EVOKER_FORT_VILLAGER_GUARD_TOWER_POOL = key("evoker_fort/villager_guard_tower_pool");
    public static final ResourceKey<StructureTemplatePool> EVOKER_FORT_VILLAGER_SPAWN_POOL = key("evoker_fort/villager_spawn_pool");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_BASEMENT = key("ice_spider_den/basement");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_CAVERN_CAVERN_EXTENSIONS = key("ice_spider_den/cavern/cavern_extensions");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_CAVERN_CAVERN_OPENING = key("ice_spider_den/cavern/cavern_opening");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_CAVERN_CAVERN_OPENING_LOWER = key("ice_spider_den/cavern/cavern_opening_lower");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_CAVERN_FORT = key("ice_spider_den/cavern_fort");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_DUNGEON_CAVE_CONNECTOR = key("ice_spider_den/dungeon/cave_connector");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_DUNGEON_DUNGEON = key("ice_spider_den/dungeon/dungeon");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_DUNGEON_DUNGEON_NO_DEADENDS = key("ice_spider_den/dungeon/dungeon_no_deadends");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_DUNGEON_DUNGEON_START = key("ice_spider_den/dungeon/dungeon_start");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_DUNGEON_FALLBACK = key("ice_spider_den/dungeon/fallback");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_DUNGEON_FORT_TO_DUNGEON = key("ice_spider_den/dungeon/fort_to_dungeon");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_DUNGEON_INTERIOR_5X5_DECORATOR = key("ice_spider_den/dungeon/interior/5x5_decorator");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_DUNGEON_MAYBE_CAVE_CONNECTOR = key("ice_spider_den/dungeon/maybe_cave_connector");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_STAIRWELL_TO_CAVERN = key("ice_spider_den/stairwell_to_cavern");
    public static final ResourceKey<StructureTemplatePool> ICE_SPIDER_DEN_START_POOL = key("ice_spider_den/start_pool");
    public static final ResourceKey<StructureTemplatePool> IMPALED_ICEBREAKER_POOL = key("impaled_icebreaker_pool");
    public static final ResourceKey<StructureTemplatePool> MANGROVE_HUT_POOL = key("mangrove_hut_pool");
    public static final ResourceKey<StructureTemplatePool> MOUNTAIN_TOWER_POOL = key("mountain_tower_pool");
    public static final ResourceKey<StructureTemplatePool> PYROMANCER_TOWER_CELLAR_DUNGEON = key("pyromancer_tower/cellar_dungeon");
    public static final ResourceKey<StructureTemplatePool> PYROMANCER_TOWER_CELLAR_DUNGEON_JUNCTION = key("pyromancer_tower/cellar_dungeon_junction");
    public static final ResourceKey<StructureTemplatePool> PYROMANCER_TOWER_CELLAR_DUNGEON_ROOM_DECORATIONS = key("pyromancer_tower/cellar_dungeon_room_decorations");
    public static final ResourceKey<StructureTemplatePool> PYROMANCER_TOWER_CELLAR_ORIGIN = key("pyromancer_tower/cellar_origin");
    public static final ResourceKey<StructureTemplatePool> PYROMANCER_TOWER_FALLBACK_WALL_THIN = key("pyromancer_tower/fallback_wall_thin");
    public static final ResourceKey<StructureTemplatePool> PYROMANCER_TOWER_PYROMANCER_CELLAR_FALLBACK_POOL = key("pyromancer_tower/pyromancer_cellar_fallback_pool");
    public static final ResourceKey<StructureTemplatePool> PYROMANCER_TOWER_STAIRCASE_POOL = key("pyromancer_tower/staircase_pool");
    public static final ResourceKey<StructureTemplatePool> PYROMANCER_TOWER_START_POOL = key("pyromancer_tower/start_pool");
    public static final ResourceKey<StructureTemplatePool> PYROMANCER_TOWER_UNDERGROUND_POOL = key("pyromancer_tower/underground_pool");

    public static void bootstrap(BootstrapContext<StructureTemplatePool> context) {
        var pools = context.lookup(Registries.TEMPLATE_POOL);
        var processors = context.lookup(Registries.PROCESSOR_LIST);
        var empty = pools.getOrThrow(Pools.EMPTY);
        var ancientBattlegroundsRandomization = processors.getOrThrow(IronProcessorLists.ANCIENT_BATTLEGROUNDS_RANDOMIZATION);
        var catacombsRandomization = processors.getOrThrow(IronProcessorLists.CATACOMBS_RANDOMIZATION);
        var citadelLibraryRandomization = processors.getOrThrow(IronProcessorLists.CITADEL_LIBRARY_RANDOMIZATION);
        var citadelRandomization = processors.getOrThrow(IronProcessorLists.CITADEL_RANDOMIZATION);
        var evokerFortRandomizer = processors.getOrThrow(IronProcessorLists.EVOKER_FORT_RANDOMIZER);
        var iceSpiderDenRandomizer = processors.getOrThrow(IronProcessorLists.ICE_SPIDER_DEN_RANDOMIZER);
        var mostlyWeatherCopper = processors.getOrThrow(IronProcessorLists.MOSTLY_WEATHER_COPPER);
        var pyromancerTowerRandomization = processors.getOrThrow(IronProcessorLists.PYROMANCER_TOWER_RANDOMIZATION);
        var randomizeMudBricks = processors.getOrThrow(IronProcessorLists.RANDOMIZE_MUD_BRICKS);
        var weatherStoneBlocks = processors.getOrThrow(IronProcessorLists.WEATHER_STONE_BLOCKS);

        context.register(
                BATTLEGROUND_BRANCH_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("battleground/branch_1", ancientBattlegroundsRandomization), 4),
                        Pair.of(single("battleground/branch_2", ancientBattlegroundsRandomization), 4),
                        Pair.of(single("battleground/branch_3", ancientBattlegroundsRandomization), 2),
                        Pair.of(single("battleground/branch_4", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/branch_5", ancientBattlegroundsRandomization), 2),
                        Pair.of(single("battleground/branch_dead_end", ancientBattlegroundsRandomization), 5)
                ))
        );

        context.register(
                BATTLEGROUND_DECORATION_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("battleground/decorations/burial_1", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/burial_2", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/burial_3", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/burial_4", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/armor_1", ancientBattlegroundsRandomization), 4),
                        Pair.of(single("battleground/decorations/armor_2", ancientBattlegroundsRandomization), 3),
                        Pair.of(single("battleground/decorations/banner", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/banner_2", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/wall_1", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/wall_2", ancientBattlegroundsRandomization), 4),
                        Pair.of(single("battleground/decorations/wall_3", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/wall_4", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/wall_5", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/wall_6", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/wall_7", ancientBattlegroundsRandomization), 4),
                        Pair.of(single("battleground/decorations/fossil", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/skull_pile", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/hill_1", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/hill_2", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/hill_3", ancientBattlegroundsRandomization), 1),
                        Pair.of(single("battleground/decorations/piglin_camp", ancientBattlegroundsRandomization), 2)
                ))
        );

        context.register(
                BATTLEGROUND_START_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("battleground/origin", ancientBattlegroundsRandomization), 1)
                ))
        );

        context.register(
                CATACOMBS_CATACOMBS_START_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("catacombs/catacombs_origin", catacombsRandomization, TerrainAdjustment.BURY), 1)
                ))
        );

        context.register(
                CATACOMBS_FALLBACK_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("catacombs/end_hallway_wall", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/end_room_wall", catacombsRandomization, TerrainAdjustment.BURY), 1)
                ))
        );

        context.register(
                CATACOMBS_HALLWAY_POOL,
                new StructureTemplatePool(pools.getOrThrow(CATACOMBS_FALLBACK_POOL), List.of(
                        Pair.of(individualTerrain("catacombs/hallway/hallway_straight", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/hallway/hallway_straight_2", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/hallway/hallway_straight_trapped", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/hallway/hallway_tee_1", catacombsRandomization, TerrainAdjustment.BURY), 2),
                        Pair.of(individualTerrain("catacombs/hallway/hallway_tee_2", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/hallway/hallway_turn_1", catacombsRandomization, TerrainAdjustment.BURY), 2)
                ))
        );

        context.register(
                CATACOMBS_ROOM_HALF_POOL,
                new StructureTemplatePool(pools.getOrThrow(CATACOMBS_FALLBACK_POOL), List.of(
                        Pair.of(individualTerrain("catacombs/room/armorstand", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/balcony", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/boiler", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/crypt_1", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/crypt_2", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/large_crypt_1", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/dormitories_1", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/dormitories_2", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/double_storage", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/dropdown_hallway", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/hallway_connector", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/ravager_prison", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/reception", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/small_spawner_1", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/small_storage_1", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/small_storage_1", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/small_storage_2", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/small_storage_3", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/study_platform", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/trap_pitfall", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/trap_jail", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/wall_crypt", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/stair_split", catacombsRandomization, TerrainAdjustment.BURY), 1)
                ))
        );

        context.register(
                CATACOMBS_ROOM_OR_HALLWAY_POOL,
                new StructureTemplatePool(pools.getOrThrow(CATACOMBS_FALLBACK_POOL), List.of(
                        Pair.of(individualTerrain("catacombs/room_origin_1", catacombsRandomization, TerrainAdjustment.BURY), 8),
                        Pair.of(individualTerrain("catacombs/room_origin_2", catacombsRandomization, TerrainAdjustment.BURY), 6),
                        Pair.of(individualTerrain("catacombs/room_origin_arch", catacombsRandomization, TerrainAdjustment.BURY), 6),
                        Pair.of(individualTerrain("catacombs/room_origin_zigzag", catacombsRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("catacombs/room_origin_spawner_1", catacombsRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("catacombs/room/hallway_connector", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/balcony", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/dropdown_hallway", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/hallway/hallway_spiral_stairs", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/hallway/hallway_turn_1", catacombsRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("catacombs/room/stair_split", catacombsRandomization, TerrainAdjustment.BURY), 1)
                ))
        );

        context.register(
                CATACOMBS_THRONE_ARMOR_STAND,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("catacombs/throne_room/throne_armor_stand", catacombsRandomization, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                CATACOMBS_THRONE_ROOM_VAULT,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("catacombs/throne_room/vault_block", catacombsRandomization, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                CITADEL_ARMOR_STANDS,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("citadel/armor_stands/default/light", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/default/heavy", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/default/flamberge", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/kneeling/light", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/kneeling/heavy", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/kneeling/flamberge", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/heroic/light", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/heroic/heavy", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/heroic/flamberge", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/stoic/light", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/stoic/heavy", citadelLibraryRandomization), 1),
                        Pair.of(single("citadel/armor_stands/stoic/flamberge", citadelLibraryRandomization), 1)
                ))
        );

        context.register(
                CITADEL_ENTRANCE_TOWER_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("citadel/citadel_entrance_tower", citadelRandomization), 1)
                ))
        );

        context.register(
                CITADEL_RAMPART_ALL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("citadel/rampart/straight", citadelRandomization), 2),
                        Pair.of(single("citadel/rampart/straight_destroyed_01", citadelRandomization), 2),
                        Pair.of(single("citadel/rampart/straight_destroyed_02", citadelRandomization), 2),
                        Pair.of(single("citadel/rampart/junction_four_tower", citadelRandomization), 2),
                        Pair.of(single("citadel/rampart/tower", citadelRandomization), 2),
                        Pair.of(single("citadel/rampart/straight_overgrown", citadelRandomization), 1)
                ))
        );

        context.register(
                CITADEL_RAMPART_DECORATION_RAMPART,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("citadel/rampart/decoration/rampart/armor_piles", citadelRandomization), 4),
                        Pair.of(single("citadel/rampart/decoration/rampart/barrels", citadelRandomization), 2),
                        Pair.of(single("citadel/rampart/decoration/rampart/chest", citadelRandomization), 2),
                        Pair.of(single("citadel/rampart/decoration/rampart/brazier", citadelRandomization), 6),
                        Pair.of(single("citadel/rampart/decoration/rampart/spawner", citadelRandomization), 3),
                        Pair.of(single("citadel/rampart/decoration/rampart/empty", citadelRandomization), 4),
                        Pair.of(single("citadel/rampart/decoration/rampart/rubble_1", citadelRandomization), 4),
                        Pair.of(single("citadel/rampart/decoration/rampart/rubble_2", citadelRandomization), 4),
                        Pair.of(single("citadel/rampart/decoration/rampart/rubble_3", citadelRandomization), 4)
                ))
        );

        context.register(
                CITADEL_RAMPART_DECORATION_TROPHY,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("citadel/rampart/decoration/trophy/chest", citadelRandomization), 2),
                        Pair.of(single("citadel/rampart/decoration/trophy/brazier", citadelRandomization), 3),
                        Pair.of(single("citadel/rampart/decoration/trophy/spawner", citadelRandomization), 3),
                        Pair.of(single("citadel/rampart/decoration/trophy/empty", citadelRandomization), 1),
                        Pair.of(single("citadel/rampart/decoration/trophy/secret_piglin", citadelRandomization), 1)
                ))
        );

        context.register(
                CITADEL_RAMPART_STRAIGHT,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("citadel/rampart/straight", citadelRandomization), 3),
                        Pair.of(single("citadel/rampart/straight_destroyed_01", citadelRandomization), 3),
                        Pair.of(single("citadel/rampart/straight_destroyed_02", citadelRandomization), 3),
                        Pair.of(single("citadel/rampart/straight_overgrown", citadelRandomization), 1)
                ))
        );

        context.register(
                CITADEL_START_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("citadel/citadel", citadelLibraryRandomization), 1)
                ))
        );

        context.register(
                CITADEL_VAULTS,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("citadel/citadel_vault", citadelLibraryRandomization), 1)
                ))
        );

        context.register(
                EVOKER_FORT_DECORATION_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("evoker_fort/decorations/barrels", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/hay", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/iron_golem_cage", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/logs", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/potato", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/pumpkin", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/rock_1", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/rock_2", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/shack", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/targets", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/tent", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/tower", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/decorations/mobs", evokerFortRandomizer), 1)
                ))
        );

        context.register(
                EVOKER_FORT_HALVES_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(terrainMatching("evoker_fort/halves/medium_decorations", evokerFortRandomizer), 5),
                        Pair.of(terrainMatching("evoker_fort/halves/small_decorations", evokerFortRandomizer), 3),
                        Pair.of(terrainMatching("evoker_fort/halves/tree", evokerFortRandomizer), 2),
                        Pair.of(single("evoker_fort/halves/villager_cage", evokerFortRandomizer), 3),
                        Pair.of(single("evoker_fort/halves/gallows", evokerFortRandomizer), 1),
                        Pair.of(single("evoker_fort/halves/campsite", evokerFortRandomizer), 2)
                ))
        );

        context.register(
                EVOKER_FORT_NORTH_CAMP_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(terrainMatching("evoker_fort/camp_north", evokerFortRandomizer), 1)
                ))
        );

        context.register(
                EVOKER_FORT_SOUTH_CAMP_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(terrainMatching("evoker_fort/camp_south", evokerFortRandomizer), 1)
                ))
        );

        context.register(
                EVOKER_FORT_START_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("evoker_fort/tower", evokerFortRandomizer), 1)
                ))
        );

        context.register(
                EVOKER_FORT_TOWER_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("evoker_fort/tower", evokerFortRandomizer), 1)
                ))
        );

        context.register(
                EVOKER_FORT_VILLAGER_CAGE_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("evoker_fort/decorations/villager_cage_half_cage", evokerFortRandomizer), 1)
                ))
        );

        context.register(
                EVOKER_FORT_VILLAGER_GUARD_TOWER_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("evoker_fort/decorations/villager_cage_half_guard_tower", evokerFortRandomizer), 1)
                ))
        );

        context.register(
                EVOKER_FORT_VILLAGER_SPAWN_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("evoker_fort/villager_spawns/villager_normal", evokerFortRandomizer), 4),
                        Pair.of(single("evoker_fort/villager_spawns/villager_mage", evokerFortRandomizer), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_BASEMENT,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/basement", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_CAVERN_CAVERN_EXTENSIONS,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/empty", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 3),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/egg", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 1),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/ice_spike_1", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 2),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/ice_spike_2", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 2),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/ice_spike_3", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 2),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/ice_spike_4", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 2),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/mithril", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 1),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/frozen_pig", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 1),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/broken_pillar_1", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 1),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/broken_pillar_2", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 1),
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_extension/circle_henge", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 1),
                        Pair.of(emptyElement(), 70)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_CAVERN_CAVERN_OPENING,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_opening", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_CAVERN_CAVERN_OPENING_LOWER,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/cavern/cavern_opening_lower", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_CAVERN_FORT,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/cavern/fort_underground", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_BOX), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_DUNGEON_CAVE_CONNECTOR,
                new StructureTemplatePool(pools.getOrThrow(ICE_SPIDER_DEN_DUNGEON_FALLBACK), List.of(
                        Pair.of(individualTerrain("ice_spider_den/dungeon/cave/straight_connector_1", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_DUNGEON_DUNGEON,
                new StructureTemplatePool(pools.getOrThrow(ICE_SPIDER_DEN_DUNGEON_FALLBACK), List.of(
                        Pair.of(individualTerrain("ice_spider_den/dungeon/junction_cramped", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 2),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/junction_t", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/junction_t_collapsed", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 2),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/diagonal_cave_2x2", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 2),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_solid", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_chest_snow", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_ballista", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_barrel_racks", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_books", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_cell", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_pots", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_storage_1", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/dead_end_rubble_1", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/straight_collapsed", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/straight_1x2", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_secret_cave_chest", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/room_lounge_2x2", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/fallback/fallback_rubble", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_DUNGEON_DUNGEON_NO_DEADENDS,
                new StructureTemplatePool(pools.getOrThrow(ICE_SPIDER_DEN_DUNGEON_FALLBACK), List.of(
                        Pair.of(individualTerrain("ice_spider_den/dungeon/junction_cramped", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 2),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/junction_snowfall", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/junction_t", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 2),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/junction_t_collapsed", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 2)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_DUNGEON_DUNGEON_START,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/dungeon/starting_junction", iceSpiderDenRandomizer, TerrainAdjustment.ENCAPSULATE), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_DUNGEON_FALLBACK,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/dungeon/fallback/fallback_wall", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/fallback/fallback_rubble", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_DUNGEON_FORT_TO_DUNGEON,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/cavern/fort_to_dungeon", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_DUNGEON_INTERIOR_5X5_DECORATOR,
                new StructureTemplatePool(pools.getOrThrow(ICE_SPIDER_DEN_DUNGEON_INTERIOR_5X5_DECORATOR), List.of(
                        Pair.of(individualTerrain("ice_spider_den/dungeon/5x5_decorator/table_and_chairs", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/5x5_decorator/rubble_pile_1", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/5x5_decorator/snow", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/5x5_decorator/barrel_pile", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/5x5_decorator/pot_1", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/5x5_decorator/spawner", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/5x5_decorator/spawner", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/5x5_decorator/fountain", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("ice_spider_den/dungeon/5x5_decorator/statue", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_DUNGEON_MAYBE_CAVE_CONNECTOR,
                new StructureTemplatePool(pools.getOrThrow(ICE_SPIDER_DEN_DUNGEON_FALLBACK), List.of(
                        Pair.of(individualTerrain("ice_spider_den/dungeon/cave/straight_connector_1", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1),
                        Pair.of(emptyElement(), 2)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_STAIRWELL_TO_CAVERN,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/cavern/stairwell", iceSpiderDenRandomizer, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                ICE_SPIDER_DEN_START_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("ice_spider_den/fort", iceSpiderDenRandomizer, TerrainAdjustment.BEARD_THIN), 1)
                ))
        );

        context.register(
                IMPALED_ICEBREAKER_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("impaled_icebreaker", mostlyWeatherCopper), 1)
                ))
        );

        context.register(
                MANGROVE_HUT_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("mangrove_hut", randomizeMudBricks), 1)
                ))
        );

        context.register(
                MOUNTAIN_TOWER_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(single("mountain_tower", weatherStoneBlocks), 1)
                ))
        );

        context.register(
                PYROMANCER_TOWER_CELLAR_DUNGEON,
                new StructureTemplatePool(pools.getOrThrow(PYROMANCER_TOWER_PYROMANCER_CELLAR_FALLBACK_POOL), List.of(
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/cask_rack", pyromancerTowerRandomization, TerrainAdjustment.BURY), 8),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/jail_cell", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/rubble_dead_end", pyromancerTowerRandomization, TerrainAdjustment.BURY), 8),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/rubble_dead_end_2", pyromancerTowerRandomization, TerrainAdjustment.BURY), 8),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/rubble_turn", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/cracked_wall_opening", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/shelf_storage", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/junction_cramped", pyromancerTowerRandomization, TerrainAdjustment.BURY), 8),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/ledge_casks", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/dual_storage", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/dual_storage_secret", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/candle_storage", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/pot_storage", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/research", pyromancerTowerRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/research_2", pyromancerTowerRandomization, TerrainAdjustment.BURY), 1),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/statue_pass", pyromancerTowerRandomization, TerrainAdjustment.BURY), 2),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/books_with_statue", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/gargoyle_front_facicng", pyromancerTowerRandomization, TerrainAdjustment.BURY), 4)
                ))
        );

        context.register(
                PYROMANCER_TOWER_CELLAR_DUNGEON_JUNCTION,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/junction", pyromancerTowerRandomization, TerrainAdjustment.BURY), 1)
                ))
        );

        context.register(
                PYROMANCER_TOWER_CELLAR_DUNGEON_ROOM_DECORATIONS,
                new StructureTemplatePool(pools.getOrThrow(PYROMANCER_TOWER_PYROMANCER_CELLAR_FALLBACK_POOL), List.of(
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/room_decorations/barrel_single", pyromancerTowerRandomization, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/room_decorations/barrels_01", pyromancerTowerRandomization, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/room_decorations/bookshelf_01", pyromancerTowerRandomization, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/room_decorations/cobwebs", pyromancerTowerRandomization, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/room_decorations/empty", pyromancerTowerRandomization, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/room_decorations/shelf", pyromancerTowerRandomization, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/room_decorations/table_candles", pyromancerTowerRandomization, TerrainAdjustment.NONE), 1),
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/room_decorations/inscription_table", pyromancerTowerRandomization, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                PYROMANCER_TOWER_CELLAR_ORIGIN,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/stairway", pyromancerTowerRandomization, TerrainAdjustment.BURY), 1)
                ))
        );

        context.register(
                PYROMANCER_TOWER_FALLBACK_WALL_THIN,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/wall_thin", pyromancerTowerRandomization, TerrainAdjustment.BURY), 1)
                ))
        );

        context.register(
                PYROMANCER_TOWER_PYROMANCER_CELLAR_FALLBACK_POOL,
                new StructureTemplatePool(pools.getOrThrow(PYROMANCER_TOWER_FALLBACK_WALL_THIN), List.of(
                        Pair.of(individualTerrain("pyromancer_tower/cellar_dungeon/wall", pyromancerTowerRandomization, TerrainAdjustment.BURY), 1)
                ))
        );

        context.register(
                PYROMANCER_TOWER_STAIRCASE_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("pyromancer_tower/staircase", pyromancerTowerRandomization, TerrainAdjustment.NONE), 1)
                ))
        );

        context.register(
                PYROMANCER_TOWER_START_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("pyromancer_tower/tower", pyromancerTowerRandomization, TerrainAdjustment.BEARD_THIN), 1)
                ))
        );

        context.register(
                PYROMANCER_TOWER_UNDERGROUND_POOL,
                new StructureTemplatePool(empty, List.of(
                        Pair.of(individualTerrain("pyromancer_tower/basement", pyromancerTowerRandomization, TerrainAdjustment.BURY), 1)
                ))
        );
    }

    private static ResourceKey<StructureTemplatePool> key(String name) {
        return ResourceKey.create(Registries.TEMPLATE_POOL, IronsSpellbooks.id(name));
    }

    private static StructurePoolElement emptyElement() {
        return StructurePoolElement.empty().apply(Projection.RIGID);
    }

    private static StructurePoolElement single(String location, Holder<StructureProcessorList> processors) {
        return StructurePoolElement.single(IronsSpellbooks.id(location).toString(), processors).apply(Projection.RIGID);
    }

    private static StructurePoolElement terrainMatching(String location, Holder<StructureProcessorList> processors) {
        return StructurePoolElement.single(IronsSpellbooks.id(location).toString(), processors).apply(Projection.TERRAIN_MATCHING);
    }

    private static StructurePoolElement individualTerrain(String location, Holder<StructureProcessorList> processors, TerrainAdjustment terrainAdjustment) {
        return new IndividualTerrainStructurePoolElement(Either.left(IronsSpellbooks.id(location)), processors, Projection.RIGID, Optional.empty(), terrainAdjustment);
    }
}
