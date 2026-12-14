package io.redspace.ironsspellbooks.datagen.worldgen;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride.BoundingBoxType;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class IronStructures {
    public static final ResourceKey<Structure> ANCIENT_BATTLEGROUND = key("ancient_battleground");
    public static final ResourceKey<Structure> CATACOMBS = key("catacombs");
    public static final ResourceKey<Structure> CITADEL = key("citadel");
    public static final ResourceKey<Structure> EVOKER_FORT = key("evoker_fort");
    public static final ResourceKey<Structure> ICE_SPIDER_DEN = key("ice_spider_den");
    public static final ResourceKey<Structure> IMPALED_ICEBREAKER = key("impaled_icebreaker");
    public static final ResourceKey<Structure> MANGROVE_HUT = key("mangrove_hut");
    public static final ResourceKey<Structure> MOUNTAIN_TOWER = key("mountain_tower");
    public static final ResourceKey<Structure> PYROMANCER_TOWER = key("pyromancer_tower");

    public static void bootstrap(BootstrapContext<Structure> context) {
        var biomes = context.lookup(Registries.BIOME);
        var pools = context.lookup(Registries.TEMPLATE_POOL);

        context.register(
                ANCIENT_BATTLEGROUND,
                jigsaw(
                        settings(biomes.getOrThrow(BiomeTags.HAS_BASTION_REMNANT), Map.of(), GenerationStep.Decoration.UNDERGROUND_DECORATION, TerrainAdjustment.BEARD_BOX),
                        pools.getOrThrow(IronTemplatePools.BATTLEGROUND_START_POOL),
                        4,
                        UniformHeight.of(VerticalAnchor.absolute(35), VerticalAnchor.absolute(75)),
                        Optional.empty(),
                        116,
                        LiquidSettings.IGNORE_WATERLOGGING
                )
        );

        context.register(
                CATACOMBS,
                jigsaw(
                        settings(
                                biomes.getOrThrow(ModTags.HAS_STRUCTURE_CATACOMBS),
                                Map.of(MobCategory.MONSTER, new StructureSpawnOverride(BoundingBoxType.PIECE, WeightedRandomList.create(
                                        new SpawnerData(EntityRegistry.CATACOMBS_ZOMBIE.get(), 10, 1, 1),
                                        new SpawnerData(EntityType.SKELETON, 5, 1, 1),
                                        new SpawnerData(EntityRegistry.NECROMANCER.get(), 2, 1, 1)
                                ))),
                                GenerationStep.Decoration.UNDERGROUND_DECORATION,
                                TerrainAdjustment.BURY
                        ),
                        pools.getOrThrow(IronTemplatePools.CATACOMBS_CATACOMBS_START_POOL),
                        7,
                        UniformHeight.of(VerticalAnchor.absolute(-40), VerticalAnchor.absolute(20)),
                        Optional.empty(),
                        96,
                        LiquidSettings.IGNORE_WATERLOGGING
                )
        );

        context.register(
                CITADEL,
                jigsaw(
                        settings(
                                biomes.getOrThrow(BiomeTags.HAS_BASTION_REMNANT),
                                Map.of(
                                        MobCategory.AMBIENT, noSpawns(),
                                        MobCategory.AXOLOTLS, noSpawns(),
                                        MobCategory.CREATURE, noSpawns(),
                                        MobCategory.MISC, noSpawns(),
                                        MobCategory.MONSTER, noSpawns(),
                                        MobCategory.UNDERGROUND_WATER_CREATURE, noSpawns(),
                                        MobCategory.WATER_AMBIENT, noSpawns(),
                                        MobCategory.WATER_CREATURE, noSpawns()
                                ),
                                GenerationStep.Decoration.FLUID_SPRINGS,
                                TerrainAdjustment.BEARD_BOX
                        ),
                        pools.getOrThrow(IronTemplatePools.CITADEL_START_POOL),
                        7,
                        ConstantHeight.of(VerticalAnchor.absolute(33)),
                        Optional.empty(),
                        116,
                        LiquidSettings.IGNORE_WATERLOGGING
                )
        );

        context.register(
                EVOKER_FORT,
                jigsaw(
                        settings(
                                biomes.getOrThrow(ModTags.HAS_STRUCTURE_EVOKER_FORT),
                                Map.of(MobCategory.MONSTER, new StructureSpawnOverride(BoundingBoxType.PIECE, WeightedRandomList.create(
                                        new SpawnerData(EntityType.PILLAGER, 10, 2, 3),
                                        new SpawnerData(EntityType.VINDICATOR, 5, 4, 4)
                                ))),
                                GenerationStep.Decoration.SURFACE_STRUCTURES,
                                TerrainAdjustment.BEARD_BOX
                        ),
                        pools.getOrThrow(IronTemplatePools.EVOKER_FORT_START_POOL),
                        7,
                        ConstantHeight.of(VerticalAnchor.absolute(0)),
                        Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                        96,
                        LiquidSettings.IGNORE_WATERLOGGING
                )
        );

        context.register(
                ICE_SPIDER_DEN,
                jigsaw(
                        settings(biomes.getOrThrow(ModTags.HAS_STRUCTURE_ICE_SPIDER_DEN), Map.of(), GenerationStep.Decoration.UNDERGROUND_DECORATION, TerrainAdjustment.BEARD_BOX),
                        pools.getOrThrow(IronTemplatePools.ICE_SPIDER_DEN_START_POOL),
                        13,
                        ConstantHeight.of(VerticalAnchor.absolute(0)),
                        Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                        100,
                        LiquidSettings.IGNORE_WATERLOGGING
                )
        );

        context.register(
                IMPALED_ICEBREAKER,
                jigsaw(
                        settings(biomes.getOrThrow(ModTags.HAS_STRUCTURE_IMPALED_ICEBREAKER), Map.of(), GenerationStep.Decoration.UNDERGROUND_DECORATION, TerrainAdjustment.NONE),
                        pools.getOrThrow(IronTemplatePools.IMPALED_ICEBREAKER_POOL),
                        4,
                        ConstantHeight.of(VerticalAnchor.absolute(-1)),
                        Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                        116,
                        LiquidSettings.APPLY_WATERLOGGING
                )
        );

        context.register(
                MANGROVE_HUT,
                jigsaw(
                        settings(biomes.getOrThrow(ModTags.HAS_STRUCTURE_MANGROVE_HUT), Map.of(), GenerationStep.Decoration.SURFACE_STRUCTURES, TerrainAdjustment.BEARD_THIN),
                        pools.getOrThrow(IronTemplatePools.MANGROVE_HUT_POOL),
                        2,
                        ConstantHeight.of(VerticalAnchor.absolute(-2)),
                        Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                        20,
                        LiquidSettings.APPLY_WATERLOGGING
                )
        );

        context.register(
                MOUNTAIN_TOWER,
                jigsaw(
                        settings(biomes.getOrThrow(ModTags.HAS_STRUCTURE_MOUNTAIN_TOWER), Map.of(), GenerationStep.Decoration.SURFACE_STRUCTURES, TerrainAdjustment.BEARD_THIN),
                        pools.getOrThrow(IronTemplatePools.MOUNTAIN_TOWER_POOL),
                        2,
                        ConstantHeight.of(VerticalAnchor.absolute(0)),
                        Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                        20,
                        LiquidSettings.IGNORE_WATERLOGGING
                )
        );

        context.register(
                PYROMANCER_TOWER,
                jigsaw(
                        settings(biomes.getOrThrow(ModTags.HAS_STRUCTURE_PYROMANCER_TOWER), Map.of(), GenerationStep.Decoration.UNDERGROUND_DECORATION, TerrainAdjustment.BEARD_THIN),
                        pools.getOrThrow(IronTemplatePools.PYROMANCER_TOWER_START_POOL),
                        7,
                        ConstantHeight.of(VerticalAnchor.absolute(0)),
                        Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                        96,
                        LiquidSettings.IGNORE_WATERLOGGING
                )
        );
    }

    private static ResourceKey<Structure> key(String name) {
        return ResourceKey.create(Registries.STRUCTURE, IronsSpellbooks.id(name));
    }

    private static Structure.StructureSettings settings(HolderSet<Biome> biomes, Map<MobCategory, StructureSpawnOverride> spawnOverrides, GenerationStep.Decoration step, TerrainAdjustment terrainAdaptation) {
        return new Structure.StructureSettings(biomes, spawnOverrides, step, terrainAdaptation);
    }

    private static StructureSpawnOverride noSpawns() {
        return new StructureSpawnOverride(BoundingBoxType.STRUCTURE, WeightedRandomList.create());
    }

    private static JigsawStructure jigsaw(Structure.StructureSettings settings, Holder<StructureTemplatePool> startPool, int size, HeightProvider startHeight, Optional<Heightmap.Types> projectStartToHeightmap, int maxDistanceFromCenter, LiquidSettings liquidSettings) {
        return new JigsawStructure(settings, startPool, Optional.empty(), size, startHeight, false, projectStartToHeightmap, maxDistanceFromCenter, List.of(), JigsawStructure.DEFAULT_DIMENSION_PADDING, liquidSettings);
    }
}
