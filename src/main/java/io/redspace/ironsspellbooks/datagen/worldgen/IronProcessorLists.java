package io.redspace.ironsspellbooks.datagen.worldgen;

import io.redspace.ironslib.statue.worldgen.RandomizePlayerStatueProcessor;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import io.redspace.ironsspellbooks.worldgen.ClearVaultDataProcessor;
import io.redspace.ironsspellbooks.worldgen.HandleLitBlocksProcessor;
import io.redspace.ironsspellbooks.worldgen.StructureFoundationProcessor;
import io.redspace.ironsspellbooks.worldgen.WeatherCopperProcessor;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;

import java.util.List;
import java.util.Map;

public class IronProcessorLists {
    public static final ResourceKey<StructureProcessorList> ANCIENT_BATTLEGROUNDS_RANDOMIZATION = key("ancient_battlegrounds_randomization");
    public static final ResourceKey<StructureProcessorList> CATACOMBS_RANDOMIZATION = key("catacombs_randomization");
    public static final ResourceKey<StructureProcessorList> CITADEL_LIBRARY_RANDOMIZATION = key("citadel_library_randomization");
    public static final ResourceKey<StructureProcessorList> CITADEL_RANDOMIZATION = key("citadel_randomization");
    public static final ResourceKey<StructureProcessorList> EVOKER_FORT_RANDOMIZER = key("evoker_fort_randomizer");
    public static final ResourceKey<StructureProcessorList> ICE_SPIDER_DEN_RANDOMIZER = key("ice_spider_den_randomizer");
    public static final ResourceKey<StructureProcessorList> MOSTLY_WEATHER_COPPER = key("mostly_weather_copper");
    public static final ResourceKey<StructureProcessorList> PYROMANCER_TOWER_RANDOMIZATION = key("pyromancer_tower_randomization");
    public static final ResourceKey<StructureProcessorList> RANDOMIZE_DEEPSLATE = key("randomize_deepslate");
    public static final ResourceKey<StructureProcessorList> RANDOMIZE_MUD_BRICKS = key("randomize_mud_bricks");
    public static final ResourceKey<StructureProcessorList> WEATHER_STONE_BLOCKS = key("weather_stone_blocks");

    public static void bootstrap(BootstrapContext<StructureProcessorList> context) {
        var blocks = context.lookup(Registries.BLOCK);

        register(
                context,
                ANCIENT_BATTLEGROUNDS_RANDOMIZATION,
                rules(
                        replace(Blocks.DEEPSLATE_BRICKS, 0.35f, Blocks.CRACKED_DEEPSLATE_BRICKS),
                        replace(Blocks.DEEPSLATE_BRICKS, 0.1f, Blocks.DEEPSLATE),
                        replace(Blocks.SOUL_SOIL, 0.25f, Blocks.SOUL_SAND),
                        replace(Blocks.OBSIDIAN, 0.7f, Blocks.CRYING_OBSIDIAN),
                        replace(BlockRegistry.ARMOR_PILE_BLOCK.get(), 0.25f, Blocks.AIR),
                        replace(Blocks.SKELETON_SKULL, 0.3f, Blocks.AIR),
                        replace(Blocks.WITHER_SKELETON_SKULL, 0.7f, Blocks.AIR)
                )
        );

        register(
                context,
                CATACOMBS_RANDOMIZATION,
                new RandomizePlayerStatueProcessor(),
                new ClearVaultDataProcessor(),
                rules(
                        replace(Blocks.STONE_BRICKS, 0.25f, Blocks.CRACKED_STONE_BRICKS),
                        replace(Blocks.DECORATED_POT, 0.15f, Blocks.AIR),
                        replace(Blocks.DECORATED_POT, 0.35f, Blocks.FLOWER_POT),
                        replace(Blocks.STONE_BRICKS, 0.15f, Blocks.TUFF),
                        replace(Blocks.STONE_BRICKS, 0.15f, Blocks.STONE),
                        replace(Blocks.COBBLESTONE, 0.5f, Blocks.MOSSY_COBBLESTONE)
                )
        );

        register(
                context,
                CITADEL_LIBRARY_RANDOMIZATION,
                new StructureFoundationProcessor(Blocks.BLACKSTONE.defaultBlockState()),
                new ClearVaultDataProcessor(),
                new HandleLitBlocksProcessor(0.65, Map.of()),
                rules(
                        replace(Blocks.BARREL, 0.85f, BlockRegistry.WISEWOOD_BOOKSHELF.get()),
                        replace(Blocks.DEEPSLATE_BRICKS, 0.35f, Blocks.CRACKED_DEEPSLATE_BRICKS),
                        replace(Blocks.DEEPSLATE_BRICKS, 0.08f, Blocks.CRACKED_DEEPSLATE_TILES),
                        replace(BlockRegistry.ARMOR_PILE_BLOCK.get(), 0.75f, Blocks.AIR),
                        replace(BlockRegistry.BOOK_STACK.get(), 0.4f, Blocks.AIR),
                        replace(Blocks.NETHER_BRICKS, 0.3f, Blocks.CRACKED_NETHER_BRICKS),
                        replace(Blocks.POLISHED_BLACKSTONE_BRICKS, 0.5f, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS),
                        replace(Blocks.POLISHED_BLACKSTONE, 0.15f, Blocks.BLACKSTONE)
                )
        );

        register(
                context,
                CITADEL_RANDOMIZATION,
                new StructureFoundationProcessor(Blocks.BLACKSTONE.defaultBlockState()),
                new ClearVaultDataProcessor(),
                new HandleLitBlocksProcessor(0.65, Map.of()),
                rules(
                        replace(Blocks.DEEPSLATE_BRICKS, 0.35f, Blocks.CRACKED_DEEPSLATE_BRICKS),
                        replace(Blocks.DEEPSLATE_BRICKS, 0.08f, Blocks.CRACKED_DEEPSLATE_TILES),
                        replace(BlockRegistry.ARMOR_PILE_BLOCK.get(), 0.75f, Blocks.AIR),
                        replace(BlockRegistry.BOOK_STACK.get(), 0.4f, Blocks.AIR),
                        replace(Blocks.NETHER_BRICKS, 0.3f, Blocks.CRACKED_NETHER_BRICKS),
                        replace(Blocks.POLISHED_BLACKSTONE_BRICKS, 0.5f, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS),
                        replace(Blocks.POLISHED_BLACKSTONE, 0.15f, Blocks.BLACKSTONE)
                )
        );

        register(
                context,
                EVOKER_FORT_RANDOMIZER,
                rules(
                        replace(Blocks.STONE_BRICKS, 0.2f, Blocks.STONE),
                        replace(Blocks.STONE_BRICKS, 0.2f, Blocks.CRACKED_STONE_BRICKS),
                        replace(Blocks.COBBLESTONE, 0.5f, Blocks.MOSSY_COBBLESTONE),
                        replace(Blocks.COARSE_DIRT, 0.3f, Blocks.PODZOL),
                        replace(Blocks.COARSE_DIRT, 0.3f, Blocks.PACKED_MUD),
                        replace(Blocks.COARSE_DIRT, 0.3f, Blocks.ROOTED_DIRT)
                )
        );

        register(
                context,
                ICE_SPIDER_DEN_RANDOMIZER,
                new RandomizePlayerStatueProcessor(),
                new BlockRotProcessor(blocks.getOrThrow(ModTags.ICE_SPIDER_DEN_REPLACEABLE), 0.95f),
                rules(
                        replace(Blocks.BLUE_ICE, 0.5f, Blocks.PACKED_ICE),
                        replace(BlockRegistry.MITHRIL_ORE.get(), 0.5f, Blocks.BLUE_ICE),
                        replace(Blocks.BLUE_ICE, 0.25f, Blocks.STONE),
                        replace(Blocks.PACKED_ICE, 0.5f, Blocks.STONE),
                        replace(Blocks.STONE_BRICKS, 0.4f, Blocks.CRACKED_STONE_BRICKS),
                        replace(Blocks.COBWEB, 0.35f, Blocks.AIR),
                        replace(BlockRegistry.BOOK_STACK.get(), 0.25f, Blocks.AIR),
                        replace(Blocks.DECORATED_POT, 0.15f, Blocks.AIR),
                        replace(Blocks.DECORATED_POT, 0.35f, Blocks.FLOWER_POT)
                )
        );

        register(context, MOSTLY_WEATHER_COPPER, new WeatherCopperProcessor(0.5f));

        register(
                context,
                PYROMANCER_TOWER_RANDOMIZATION,
                new RandomizePlayerStatueProcessor(),
                rules(
                        replace(Blocks.DECORATED_POT, 0.1f, Blocks.AIR),
                        replace(BlockRegistry.BOOK_STACK.get(), 0.2f, Blocks.AIR),
                        replace(Blocks.DECORATED_POT, 0.3f, Blocks.FLOWER_POT),
                        replace(Blocks.MOSSY_STONE_BRICKS, 0.3f, Blocks.STONE_BRICKS),
                        replace(Blocks.MOSSY_COBBLESTONE, 0.3f, Blocks.MOSSY_STONE_BRICKS),
                        replace(Blocks.MOSS_BLOCK, 0.3f, Blocks.MOSSY_COBBLESTONE),
                        replace(Blocks.STONE_BRICKS, 0.25f, Blocks.CRACKED_STONE_BRICKS),
                        replace(Blocks.STONE_BRICKS, 0.25f, Blocks.STONE),
                        replace(Blocks.COBBLESTONE, 0.2f, Blocks.TUFF),
                        replace(Blocks.SPRUCE_PLANKS, 0.2f, Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z)),
                        replace(Blocks.POLISHED_ANDESITE, 0.25f, Blocks.ANDESITE),
                        replace(Blocks.GRASS_BLOCK, 1.0f, Blocks.MOSS_BLOCK)
                )
        );

        register(
                context,
                RANDOMIZE_DEEPSLATE,
                rules(
                        replace(Blocks.DEEPSLATE_BRICKS, 0.1f, Blocks.DEEPSLATE_REDSTONE_ORE)
                )
        );

        register(
                context,
                RANDOMIZE_MUD_BRICKS,
                rules(
                        replace(Blocks.MUD_BRICKS, 0.15f, Blocks.BROWN_MUSHROOM_BLOCK),
                        replace(Blocks.MUD_BRICKS, 0.1f, Blocks.PACKED_MUD)
                )
        );

        register(
                context,
                WEATHER_STONE_BLOCKS,
                rules(
                        replace(Blocks.STONE_BRICKS, 0.2f, Blocks.CRACKED_STONE_BRICKS),
                        replace(Blocks.STONE_BRICKS, 0.2f, Blocks.MOSSY_STONE_BRICKS),
                        replace(Blocks.COBBLESTONE, 0.5f, Blocks.MOSSY_COBBLESTONE)
                )
        );
    }

    private static ResourceKey<StructureProcessorList> key(String name) {
        return ResourceKey.create(Registries.PROCESSOR_LIST, IronsSpellbooks.id(name));
    }

    private static void register(BootstrapContext<StructureProcessorList> context, ResourceKey<StructureProcessorList> key, StructureProcessor... processors) {
        context.register(key, new StructureProcessorList(List.of(processors)));
    }

    private static RuleProcessor rules(ProcessorRule... rules) {
        return new RuleProcessor(List.of(rules));
    }

    private static ProcessorRule replace(Block input, float probability, Block output) {
        return replace(input, probability, output.defaultBlockState());
    }

    private static ProcessorRule replace(Block input, float probability, BlockState output) {
        return new ProcessorRule(new RandomBlockMatchTest(input, probability), AlwaysTrueTest.INSTANCE, output);
    }
}
