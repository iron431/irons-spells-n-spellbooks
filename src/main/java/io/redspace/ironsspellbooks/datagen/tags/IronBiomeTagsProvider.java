package io.redspace.ironsspellbooks.datagen.tags;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class IronBiomeTagsProvider extends BiomeTagsProvider {
    public IronBiomeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, IronsSpellbooks.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        tag(ModTags.ICE_SPIDER_PATROLS)
            .addTags(
                Tags.Biomes.IS_SNOWY,
                Tags.Biomes.IS_ICY
            )
            .remove(Tags.Biomes.IS_OCEAN);

        tag(ModTags.HAS_STRUCTURE_CATACOMBS)
            .addTags(
                BiomeTags.IS_HILL,
                BiomeTags.IS_TAIGA,
                BiomeTags.IS_JUNGLE,
                BiomeTags.IS_FOREST
            )
            .add(
                Biomes.STONY_SHORE,
                Biomes.ICE_SPIKES,
                Biomes.WINDSWEPT_SAVANNA,
                Biomes.DESERT,
                Biomes.SAVANNA,
                Biomes.SNOWY_PLAINS,
                Biomes.PLAINS,
                Biomes.SUNFLOWER_PLAINS,
                Biomes.SWAMP,
                Biomes.MANGROVE_SWAMP,
                Biomes.SAVANNA_PLATEAU,
                Biomes.DRIPSTONE_CAVES,
                Biomes.LUSH_CAVES
            );

        tag(ModTags.HAS_STRUCTURE_EVOKER_FORT)
            .addTags(
                BiomeTags.IS_HILL,
                BiomeTags.IS_FOREST,
                Tags.Biomes.IS_DESERT,
                Tags.Biomes.IS_PLAINS
            )
            .add(
                Biomes.WINDSWEPT_SAVANNA,
                Biomes.SAVANNA,
                Biomes.SAVANNA_PLATEAU
            );

        tag(ModTags.HAS_STRUCTURE_ICE_SPIDER_DEN)
            .addTags(
                Tags.Biomes.IS_SNOWY,
                Tags.Biomes.IS_ICY
            )
            .remove(Tags.Biomes.IS_MOUNTAIN)
            .remove(Tags.Biomes.IS_OCEAN);

        tag(ModTags.HAS_STRUCTURE_IMPALED_ICEBREAKER)
            .add(
                Biomes.DEEP_FROZEN_OCEAN,
                Biomes.FROZEN_OCEAN,
                Biomes.ICE_SPIKES,
                Biomes.FROZEN_PEAKS
            )
            .addOptional(ResourceLocation.fromNamespaceAndPath("terralith", "frozen_cliffs"))
            .addOptional(ResourceLocation.fromNamespaceAndPath("terralith", "glacial_chasm"));

        tag(ModTags.HAS_STRUCTURE_MANGROVE_HUT).addTag(Tags.Biomes.IS_SWAMP);

        tag(ModTags.HAS_STRUCTURE_MOUNTAIN_TOWER)
            .addTag(BiomeTags.IS_MOUNTAIN)
            .add(
                Biomes.SNOWY_PLAINS,
                Biomes.SNOWY_TAIGA,
                Biomes.GROVE,
                Biomes.ICE_SPIKES
            );

        tag(ModTags.HAS_STRUCTURE_PYROMANCER_TOWER)
            .addTags(
                BiomeTags.IS_HILL,
                BiomeTags.IS_FOREST,
                Tags.Biomes.IS_PLAINS,
                Tags.Biomes.IS_SWAMP
            );
    }
}
