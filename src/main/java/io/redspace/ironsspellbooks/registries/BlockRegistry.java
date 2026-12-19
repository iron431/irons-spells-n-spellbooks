package io.redspace.ironsspellbooks.registries;


import io.redspace.ironslib.statue.block.statue_block.decorative.DecorativeStatueBlock;
import io.redspace.ironslib.statue.block.statue_block.decorative.DecorativeStatueBlockEntity;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.block.ArmorPileBlock;
import io.redspace.ironsspellbooks.block.BloodCauldronBlock;
import io.redspace.ironsspellbooks.block.BoneVaultBlock;
import io.redspace.ironsspellbooks.block.BookStackBlock;
import io.redspace.ironsspellbooks.block.BrazierBlock;
import io.redspace.ironsspellbooks.block.CinderousVaultBlock;
import io.redspace.ironsspellbooks.block.FireflyJar;
import io.redspace.ironsspellbooks.block.VoidstoneBlock;
import io.redspace.ironsspellbooks.block.alchemist_cauldron.AlchemistCauldronBlock;
import io.redspace.ironsspellbooks.block.alchemist_cauldron.AlchemistCauldronTile;
import io.redspace.ironsspellbooks.block.arcane_anvil.ArcaneAnvilBlock;
import io.redspace.ironsspellbooks.block.chiseled_bookshelf.WisewoodChiseledBookShelfBlockEntity;
import io.redspace.ironsspellbooks.block.chiseled_bookshelf.WisewoodChiseledBookshelfBlock;
import io.redspace.ironsspellbooks.block.ice_spider_egg.CookedIceSpiderEggBlock;
import io.redspace.ironsspellbooks.block.ice_spider_egg.IceSpiderEggBlock;
import io.redspace.ironsspellbooks.block.inscription_table.InscriptionTableBlock;
import io.redspace.ironsspellbooks.block.pedestal.PedestalBlock;
import io.redspace.ironsspellbooks.block.pedestal.PedestalTile;
import io.redspace.ironsspellbooks.block.portal_frame.PocketDimensionPortalFrameBlock;
import io.redspace.ironsspellbooks.block.portal_frame.PortalFrameBlock;
import io.redspace.ironsspellbooks.block.portal_frame.PortalFrameBlockEntity;
import io.redspace.ironsspellbooks.block.scroll_forge.ScrollForgeBlock;
import io.redspace.ironsspellbooks.block.statue.tyros_statue.TyrosStatueBlock;
import io.redspace.ironsspellbooks.block.scroll_forge.ScrollForgeTile;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.Set;


public class BlockRegistry {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, IronsSpellbooks.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, IronsSpellbooks.MODID);

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        BLOCK_ENTITIES.register(eventBus);
    }

    /* ******************************
     * Block
     ****************************** */
    public static final DeferredHolder<Block, Block> INSCRIPTION_TABLE_BLOCK = BLOCKS.register("inscription_table", InscriptionTableBlock::new);
    public static final DeferredHolder<Block, Block> SCROLL_FORGE_BLOCK = BLOCKS.register("scroll_forge", ScrollForgeBlock::new);
    public static final DeferredHolder<Block, Block> PEDESTAL_BLOCK = BLOCKS.register("pedestal", PedestalBlock::new);
    public static final DeferredHolder<Block, Block> BLOOD_CAULDRON_BLOCK = BLOCKS.register("blood_cauldron", BloodCauldronBlock::new);
    public static final DeferredHolder<Block, Block> ARCANE_ANVIL_BLOCK = BLOCKS.register("arcane_anvil", ArcaneAnvilBlock::new);
    public static final DeferredHolder<Block, Block> ARMOR_PILE_BLOCK = BLOCKS.register("armor_pile", ArmorPileBlock::new);
    public static final DeferredHolder<Block, Block> ALCHEMIST_CAULDRON = BLOCKS.register("alchemist_cauldron", AlchemistCauldronBlock::new);
    public static final DeferredHolder<Block, Block> FIREFLY_JAR = BLOCKS.register("firefly_jar", FireflyJar::new);
    public static final DeferredHolder<Block, Block> PORTAL_FRAME = BLOCKS.register("portal_frame", () -> new PortalFrameBlock());
    public static final DeferredHolder<Block, Block> BRAZIER_FIRE = BLOCKS.register("brazier", () -> new BrazierBlock(false));
    public static final DeferredHolder<Block, Block> BRAZIER_SOUL = BLOCKS.register("brazier_soul", () -> new BrazierBlock(true));
    public static final DeferredHolder<Block, Block> CINDEROUS_KEYSTONE = BLOCKS.register("cinderous_soul_rune", () -> new Block(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("cinderous_soul_rune", BlockBehaviour.Properties.of().lightLevel(state -> 15).pushReaction(PushReaction.IMMOVEABLE).sound(SoundType.DEEPSLATE).noLootTable().strength(40, 1200.0F))));
    public static final DeferredHolder<Block, Block> MITHRIL_ORE = BLOCKS.register("mithril_ore", () -> new Block(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("mithril_ore", BlockBehaviour.Properties.of().lightLevel(state -> 9).mapColor(DyeColor.GRAY).requiresCorrectToolForDrops().strength(20.0F, 1200.0F).sound(SoundType.ANCIENT_DEBRIS))));
    public static final DeferredHolder<Block, Block> MITHRIL_ORE_DEEPSLATE = BLOCKS.register("deepslate_mithril_ore", () -> new Block(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("deepslate_mithril_ore", BlockBehaviour.Properties.of().lightLevel(state -> 9).mapColor(DyeColor.GRAY).requiresCorrectToolForDrops().strength(20.0F, 1200.0F).sound(SoundType.ANCIENT_DEBRIS))));
    public static final DeferredHolder<Block, Block> ICE_SPIDER_EGG = BLOCKS.register("ice_spider_egg", () -> new IceSpiderEggBlock(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("ice_spider_egg", BlockBehaviour.Properties.of().mapColor(DyeColor.GRAY).strength(3, 1).noOcclusion())));
    public static final DeferredHolder<Block, Block> COOKED_ICE_SPIDER_EGG = BLOCKS.register("cooked_ice_spider_egg",
            () -> new CookedIceSpiderEggBlock(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("cooked_ice_spider_egg", BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE).sound(SoundType.HONEY_BLOCK))));
    public static final DeferredHolder<Block, Block> BOOK_STACK = BLOCKS.register("book_stack", BookStackBlock::new);
    public static final DeferredHolder<Block, Block> WISEWOOD_PLANKS = BLOCKS.register("wisewood_planks", () -> new Block(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("wisewood_planks", BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS))));
    public static final DeferredHolder<Block, Block> WISEWOOD_BOOKSHELF = BLOCKS.register("wisewood_bookshelf", () -> new Block(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("wisewood_bookshelf", BlockBehaviour.Properties.ofFullCopy(Blocks.BOOKSHELF))));
    public static final DeferredHolder<Block, Block> GRIMY_TILES = BLOCKS.register("grimy_tiles", () -> new Block(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("grimy_tiles", BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE))));
    public static final DeferredHolder<Block, Block> WISEWOOD_CHISELLED_BOOKSHELF = BLOCKS.register("wisewood_chiseled_bookshelf", () -> new WisewoodChiseledBookshelfBlock(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("wisewood_chiseled_bookshelf", BlockBehaviour.Properties.ofFullCopy(Blocks.CHISELED_BOOKSHELF))));
    public static final DeferredHolder<Block, Block> NETHER_BRICK_PILLAR = BLOCKS.register("nether_brick_pillar", () -> new RotatedPillarBlock(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("nether_brick_pillar", BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_BRICKS))));
    public static final DeferredHolder<Block, Block> VOIDSTONE = BLOCKS.register("voidstone", VoidstoneBlock::new);
    public static final DeferredHolder<Block, Block> POCKET_PORTAL_FRAME = BLOCKS.register("pocket_dimension_portal_frame", PocketDimensionPortalFrameBlock::new);

    public static final DeferredHolder<Block, BoneVaultBlock> BONE_VAULT_BLOCK = BLOCKS.register("bone_vault", () -> new BoneVaultBlock(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("bone_vault", BlockBehaviour.Properties.ofFullCopy(Blocks.VAULT))));

    public static final DeferredHolder<Block, CinderousVaultBlock> CINDEROUS_VAULT_BLOCK = BLOCKS.register("cinderous_vault", () -> new CinderousVaultBlock(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("cinderous_vault", BlockBehaviour.Properties.ofFullCopy(Blocks.VAULT))));

    public static final DeferredHolder<Block, DecorativeStatueBlock> TYROS_STATUE_BLOCK = BLOCKS.register("tyros_statue", () -> new TyrosStatueBlock(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("tyros_statue", BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(1.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)), BlockRegistry.TYROS_STATUE_BLOCK_ENTITY));

    /* ******************************
     * Block Entity
     ****************************** */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ScrollForgeTile>> SCROLL_FORGE_TILE = BLOCK_ENTITIES.register("scroll_forge", () -> new BlockEntityType<>(ScrollForgeTile::new, Set.of(SCROLL_FORGE_BLOCK.get())));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PedestalTile>> PEDESTAL_TILE = BLOCK_ENTITIES.register("pedestal", () -> new BlockEntityType<>(PedestalTile::new, Set.of(PEDESTAL_BLOCK.get())));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlchemistCauldronTile>> ALCHEMIST_CAULDRON_TILE = BLOCK_ENTITIES.register("alchemist_cauldron", () -> new BlockEntityType<>(AlchemistCauldronTile::new, Set.of(ALCHEMIST_CAULDRON.get())));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PortalFrameBlockEntity>> PORTAL_FRAME_BLOCK_ENTITY = BLOCK_ENTITIES.register("portal_frame", () -> new BlockEntityType<>(PortalFrameBlockEntity::new, Set.of(PORTAL_FRAME.get(), POCKET_PORTAL_FRAME.get())));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WisewoodChiseledBookShelfBlockEntity>> WISEWOOD_CHISELED_BOOKSHELF_ENTITY = BLOCK_ENTITIES.register("wisewood_chiseled_bookshelf", () -> new BlockEntityType<>(WisewoodChiseledBookShelfBlockEntity::new, Set.of(WISEWOOD_CHISELLED_BOOKSHELF.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DecorativeStatueBlockEntity>> TYROS_STATUE_BLOCK_ENTITY = BLOCK_ENTITIES.register("tyros_statue",
            () -> new BlockEntityType<>(DecorativeStatueBlockEntity.from(BlockRegistry.TYROS_STATUE_BLOCK_ENTITY), Set.of(TYROS_STATUE_BLOCK.get())));

    public static Collection<DeferredHolder<Block, ? extends Block>> blocks() {
        return BLOCKS.getEntries();
    }
}
