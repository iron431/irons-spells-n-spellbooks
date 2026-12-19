package io.redspace.ironsspellbooks.registries;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.worldgen.features.ExposedAirFeature;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;

public class FeatureRegistry {
    private static final DeferredRegister<com.mojang.serialization.MapCodec<? extends Feature>> FEATURE_TYPES =
            DeferredRegister.create(Registries.FEATURE_TYPE, IronsSpellbooks.MODID);

    public static void register(IEventBus eventBus) {
        FEATURE_TYPES.register(eventBus);
    }

    public static final java.util.function.Supplier<com.mojang.serialization.MapCodec<ExposedAirFeature>> EXPOSED_AIR_FEATURE =
            FEATURE_TYPES.register("exposed_air_feature", () -> ExposedAirFeature.CODEC);

    public static final ResourceKey<Feature> MITHRIL_ORE_FEATURE =
            ResourceKey.create(Registries.FEATURE, IronsSpellbooks.id("ore_mithril_feature"));
    public static final ResourceKey<PlacedFeature> MITHRIL_ORE_PLACEMENT =
            ResourceKey.create(Registries.PLACED_FEATURE, IronsSpellbooks.id("ore_mithril_placement"));
    public static final ResourceKey<BiomeModifier> ADD_MITHRIL_TO_BIOMES =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, IronsSpellbooks.id("add_mithril_ore"));

    public static void bootstrapFeatures(BootstrapContext<Feature> context) {
        RuleTest deepslateTest = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        RuleTest stoneTest = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        List<BlockReplacement> targets = List.of(
                BlockReplacement.replace(stoneTest, BlockRegistry.MITHRIL_ORE.get().defaultBlockState()),
                BlockReplacement.replace(deepslateTest, BlockRegistry.MITHRIL_ORE_DEEPSLATE.get().defaultBlockState())
        );
        context.register(MITHRIL_ORE_FEATURE, new OreFeature(targets, 3, 1.0f));
    }

    public static void bootstrapPlacedFeature(BootstrapContext<PlacedFeature> context) {
        HolderGetter<Feature> features = context.lookup(Registries.FEATURE);
        Holder<Feature> oreFeature = features.getOrThrow(MITHRIL_ORE_FEATURE);
        List<PlacementModifier> placement = List.of(
                CountPlacement.of(7),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-63), VerticalAnchor.absolute(-38)),
                BiomeFilter.biome()
        );
        context.register(MITHRIL_ORE_PLACEMENT, new PlacedFeature(oreFeature, placement));
    }

    public static void bootstrapBiomeModifier(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> features = context.lookup(Registries.PLACED_FEATURE);
        context.register(ADD_MITHRIL_TO_BIOMES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(features.getOrThrow(MITHRIL_ORE_PLACEMENT)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                ));
    }
}