package io.redspace.ironsspellbooks.datagen;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.capabilities.magic.PocketDimensionManager;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.datagen.worldgen.IronProcessorLists;
import io.redspace.ironsspellbooks.datagen.worldgen.IronStructureSets;
import io.redspace.ironsspellbooks.datagen.worldgen.IronStructures;
import io.redspace.ironsspellbooks.datagen.worldgen.IronTemplatePools;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.registries.FeatureRegistry;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class RegistryDataGenerator extends DatapackBuiltinEntriesProvider {
    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(ForgeRegistries.Keys.BIOME_MODIFIERS, RegistryDataGenerator::bootstrapBiomeModifiers)
            .add(Registries.CONFIGURED_FEATURE, FeatureRegistry::bootstrapConfiguredFeature)
            .add(Registries.PLACED_FEATURE, FeatureRegistry::bootstrapPlacedFeature)
            .add(Registries.DAMAGE_TYPE, ISSDamageTypes::bootstrap)
            .add(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY, UpgradeOrbTypeRegistry::bootstrap)
            .add(Registries.DIMENSION_TYPE, RegistryDataGenerator::bootstrapDimensionTypes)
            .add(Registries.LEVEL_STEM, RegistryDataGenerator::bootstrapLevelStems)
            .add(Registries.PROCESSOR_LIST, IronProcessorLists::bootstrap)
            .add(Registries.TEMPLATE_POOL, IronTemplatePools::bootstrap)
            .add(Registries.STRUCTURE, IronStructures::bootstrap)
            .add(Registries.STRUCTURE_SET, IronStructureSets::bootstrap);

    private static final ResourceKey<DimensionType> POCKET_DIMENSION_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, IronsSpellbooks.id("pocket_dimension_type"));

    private static void bootstrapDimensionTypes(BootstapContext<DimensionType> context) {
        context.register(POCKET_DIMENSION_TYPE, new DimensionType(
                OptionalLong.of(0),
                false,
                true,
                false,
                false,
                1,
                false,
                false,
                0,
                32,
                0,
                BlockTags.INFINIBURN_OVERWORLD,
                IronsSpellbooks.id("pocket_dimension"),
                0,
                new DimensionType.MonsterSettings(true, false, ConstantInt.of(0), 0)
        ));
    }

    private static void bootstrapLevelStems(BootstapContext<LevelStem> context) {
        var dimensionTypes = context.lookup(Registries.DIMENSION_TYPE);
        var biomes = context.lookup(Registries.BIOME);
        var settings = new FlatLevelGeneratorSettings(
                Optional.empty(),
                biomes.getOrThrow(Biomes.THE_VOID),
                List.of()
        );
        settings.getLayersInfo().add(new FlatLayerInfo(0, Blocks.WATER));
        settings.updateLayers();
        context.register(
                ResourceKey.create(Registries.LEVEL_STEM, PocketDimensionManager.POCKET_DIMENSION.location()),
                new LevelStem(dimensionTypes.getOrThrow(POCKET_DIMENSION_TYPE), new FlatLevelSource(settings))
        );
    }

    private static void bootstrapBiomeModifiers(BootstapContext<BiomeModifier> context) {
        FeatureRegistry.bootstrapBiomeModifier(context);
        var biomes = context.lookup(Registries.BIOME);
        context.register(
                ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, IronsSpellbooks.id("necromancer_spawns")),
                new ForgeBiomeModifiers.AddSpawnsBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        List.of(new MobSpawnSettings.SpawnerData(EntityRegistry.NECROMANCER.get(), 18, 1, 1))
                )
        );
    }

    public RegistryDataGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider, BUILDER, Set.of("minecraft", IronsSpellbooks.MODID));
    }
}
