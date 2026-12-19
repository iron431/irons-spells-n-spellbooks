package io.redspace.ironsspellbooks.datagen;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.datagen.loot.IronChestLoot;
import io.redspace.ironsspellbooks.datagen.loot.IronEntityLoot;
import io.redspace.ironsspellbooks.datagen.loot.IronGenericLoot;
import io.redspace.ironsspellbooks.datagen.loot.IronGlobalLootModifierProvider;
import io.redspace.ironsspellbooks.datagen.loot.IronLootTableProviders;
import io.redspace.ironsspellbooks.datagen.tags.DamageTypeTagGenerator;
import io.redspace.ironsspellbooks.datagen.tags.IronBiomeTagsProvider;
import io.redspace.ironsspellbooks.datagen.tags.IronBlockTagsProvider;
import io.redspace.ironsspellbooks.datagen.tags.IronEntityTypeTagsProvider;
import io.redspace.ironsspellbooks.datagen.tags.IronFluidTagsProvider;
import io.redspace.ironsspellbooks.datagen.tags.IronInstrumentTagsProvider;
import io.redspace.ironsspellbooks.datagen.tags.IronItemTagsProvider;
import io.redspace.ironsspellbooks.datagen.tags.IronMobEffectTagsProvider;
import io.redspace.ironsspellbooks.datagen.tags.IronStructureTagsProvider;
import net.minecraft.DetectedVersion;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

@EventBusSubscriber(modid = IronsSpellbooks.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = event.getGenerator().getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        var provider = event.getLookupProvider();

        DatapackBuiltinEntriesProvider datapackProvider = new RegistryDataGenerator(output, provider);
        CompletableFuture<HolderLookup.Provider> lookupProvider = datapackProvider.getRegistryProvider();
        generator.addProvider(event.includeServer(), datapackProvider);
        generator.addProvider(event.includeServer(), new DamageTypeTagGenerator(output, lookupProvider, helper));
        var blockTags = new IronBlockTagsProvider(output, lookupProvider, helper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new IronItemTagsProvider(output, lookupProvider, blockTags.contentsGetter(), helper));
        generator.addProvider(event.includeServer(), new IronEntityTypeTagsProvider(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new IronFluidTagsProvider(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new IronMobEffectTagsProvider(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new IronInstrumentTagsProvider(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new IronBiomeTagsProvider(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new IronStructureTagsProvider(output, lookupProvider, helper));
        generator.addProvider(event.includeServer(), new LootTableProvider(output,
                Set.of(),
                List.of(
                        new LootTableProvider.SubProviderEntry(IronLootTableProviders.Block::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(IronChestLoot::new, LootContextParamSets.CHEST),
                        new LootTableProvider.SubProviderEntry(IronEntityLoot::new, LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(IronGenericLoot::new, LootContextParamSets.ALL_PARAMS)
                )
        ));
        generator.addProvider(event.includeServer(), new IronRecipeProvider(output));
        generator.addProvider(event.includeServer(), new IronGlobalLootModifierProvider(output));
        generator.addProvider(event.includeServer(), new IronCuriosProvider(output, helper, lookupProvider));
        generator.addProvider(event.includeServer(), new ForgeAdvancementProvider(output, lookupProvider, helper, List.of(new IronAdvancementProvider())));
        //pack.mcmeta
        generator.addProvider(true, new PackMetadataGenerator(output).add(PackMetadataSection.TYPE, new PackMetadataSection(
                Component.literal("Resources for Iron's Spells N Spellbooks"),
                DetectedVersion.BUILT_IN.getPackVersion(PackType.CLIENT_RESOURCES),
                Arrays.stream(PackType.values()).collect(Collectors.toMap(Function.identity(), DetectedVersion.BUILT_IN::getPackVersion)))));
    }
}
