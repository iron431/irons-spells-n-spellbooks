package io.redspace.ironsspellbooks.datagen.tags;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class IronBlockTagsProvider extends BlockTagsProvider {
    public IronBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, IronsSpellbooks.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        tag(ModTags.CITADEL_CAN_DECAY)
            .add(
                Blocks.DEEPSLATE,
                Blocks.DEEPSLATE_BRICKS,
                Blocks.DEEPSLATE_TILES,
                Blocks.DEEPSLATE_BRICK_SLAB,
                Blocks.DEEPSLATE_TILE_SLAB,
                Blocks.DEEPSLATE_BRICK_STAIRS,
                Blocks.DEEPSLATE_TILE_WALL,
                Blocks.DEEPSLATE_BRICK_WALL,
                Blocks.COBBLED_DEEPSLATE,
                Blocks.CRACKED_DEEPSLATE_BRICKS,
                Blocks.CRACKED_DEEPSLATE_TILES,
                Blocks.BLACKSTONE,
                Blocks.POLISHED_BLACKSTONE,
                Blocks.POLISHED_BLACKSTONE_STAIRS,
                Blocks.POLISHED_BLACKSTONE_BRICKS,
                Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS
            );

        tag(ModTags.GUARDED_BY_WIZARDS)
            .addTag(Tags.Blocks.CHESTS)
            .addTag(Tags.Blocks.BARRELS);

        tag(ModTags.ICE_SPIDER_DEN_REPLACEABLE)
            .add(
                Blocks.STONE_BRICKS,
                Blocks.STONE_BRICK_STAIRS,
                Blocks.STONE_BRICK_SLAB,
                Blocks.CRACKED_STONE_BRICKS,
                Blocks.COBBLED_DEEPSLATE
            );

        tag(ModTags.PREVENT_POCKET_DIMENSION_PLACEMENT)
            .add(
                Blocks.RESPAWN_ANCHOR,
                BlockRegistry.PORTAL_FRAME.get()
            )
            .addOptionalTag(new ResourceLocation("waystones", "waystones"))
            .addOptionalTag(new ResourceLocation("waystones", "sharestones"))
            .addOptionalTag(new ResourceLocation("waystones", "portstones"))
            .addOptional(new ResourceLocation("waystones", "warp_plate"))
            .addOptional(new ResourceLocation("ae2", "spatial_pylon"))
            .addTag(BlockTags.BEDS);

        tag(ModTags.SPECTRAL_HAMMER_MINEABLE)
            .add(
                Blocks.GRAVEL,
                Blocks.SOUL_SAND,
                Blocks.SOUL_SOIL,
                Blocks.SANDSTONE,
                Blocks.RED_SANDSTONE,
                Blocks.CALCITE,
                Blocks.SMOOTH_BASALT
            )
            .addTag(BlockTags.BASE_STONE_OVERWORLD)
            .addTag(BlockTags.BASE_STONE_NETHER)
            .addTag(BlockTags.DIRT)
            .addTag(BlockTags.SAND)
            .addTag(BlockTags.DRIPSTONE_REPLACEABLE)
            .addTag(BlockTags.TERRACOTTA)
            .addTag(BlockTags.ICE)
            .addTag(BlockTags.NYLIUM)
            .addTag(BlockTags.WART_BLOCKS);

        tag(BlockTags.ENCHANTMENT_POWER_PROVIDER)
            .add(BlockRegistry.WISEWOOD_BOOKSHELF.get());

        tag(BlockTags.FEATURES_CANNOT_REPLACE)
            .add(
                Blocks.BARREL,
                Blocks.ANCIENT_DEBRIS
            );

        tag(BlockTags.WITHER_IMMUNE)
            .add(
                BlockRegistry.VOIDSTONE.get(),
                BlockRegistry.POCKET_PORTAL_FRAME.get()
            );

        tag(BlockTags.MINEABLE_WITH_AXE)
            .add(
                BlockRegistry.INSCRIPTION_TABLE_BLOCK.get(),
                BlockRegistry.WISEWOOD_BOOKSHELF.get()
            );

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .add(
                BlockRegistry.SCROLL_FORGE_BLOCK.get(),
                BlockRegistry.ARCANE_ANVIL_BLOCK.get(),
                BlockRegistry.PEDESTAL_BLOCK.get(),
                BlockRegistry.BLOOD_CAULDRON_BLOCK.get(),
                BlockRegistry.MITHRIL_ORE.get(),
                BlockRegistry.MITHRIL_ORE_DEEPSLATE.get(),
                BlockRegistry.ARMOR_PILE_BLOCK.get(),
                BlockRegistry.ALCHEMIST_CAULDRON.get(),
                BlockRegistry.PORTAL_FRAME.get(),
                BlockRegistry.NETHER_BRICK_PILLAR.get(),
                BlockRegistry.BRAZIER_FIRE.get(),
                BlockRegistry.BRAZIER_SOUL.get(),
                BlockRegistry.BONE_VAULT_BLOCK.get(),
                BlockRegistry.CINDEROUS_VAULT_BLOCK.get(),
                BlockRegistry.TYROS_STATUE_BLOCK.get()
            )
            .addOptional(new ResourceLocation(IronsSpellbooks.MODID, "arcane_debris"));

        tag(Tags.Blocks.BOOKSHELVES)
            .add(BlockRegistry.WISEWOOD_BOOKSHELF.get());

        tag(Tags.Blocks.ORES)
            .addTag(ModTags.ORES_MITHRIL_BLOCK);

        tag(ModTags.ORES_MITHRIL_BLOCK)
            .add(
                BlockRegistry.MITHRIL_ORE.get(),
                BlockRegistry.MITHRIL_ORE_DEEPSLATE.get()
            );

        tag(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE)
            .add(BlockRegistry.MITHRIL_ORE_DEEPSLATE.get());

        tag(Tags.Blocks.ORES_IN_GROUND_STONE)
            .add(BlockRegistry.MITHRIL_ORE.get());

        tag(Tags.Blocks.NEEDS_NETHERITE_TOOL)
            .add(
                BlockRegistry.MITHRIL_ORE.get(),
                BlockRegistry.MITHRIL_ORE_DEEPSLATE.get()
            )
            .addOptional(new ResourceLocation(IronsSpellbooks.MODID, "arcane_debris"));
    }
}
