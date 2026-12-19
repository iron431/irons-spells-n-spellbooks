package io.redspace.ironsspellbooks.datagen.loot;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.block.ice_spider_egg.IceSpiderEggBlock;
import io.redspace.ironslib.statue.block.statue_block.AbstractStatueBlock;
import io.redspace.ironsspellbooks.loot.RandomizeSpellFunction;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class IronLootTableProviders {
    static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, IronsSpellbooks.id(path));
    }

    static LootItemFunction.Builder count(float value) {
        return SetItemCountFunction.setCount(ConstantValue.exactly(value));
    }

    static LootItemFunction.Builder count(float min, float max) {
        return SetItemCountFunction.setCount(UniformGenerator.between(min, max));
    }

    static LootPoolSingletonContainer.Builder<?> scroll(float minQuality, float maxQuality) {
        return scroll(minQuality, maxQuality, new SpellFilter());
    }

    static LootPoolSingletonContainer.Builder<?> scroll(float minQuality, float maxQuality, SpellFilter filter) {
        return LootItem.lootTableItem(ItemRegistry.SCROLL.get())
                .apply(RandomizeSpellFunction.builder(UniformGenerator.between(minQuality, maxQuality), filter));
    }

    static LootItemCondition.Builder lootingChance(HolderLookup.Provider registries, float unenchanted, float enchantedBase, float perLevel) {
        var looting = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        return () -> new LootItemRandomChanceWithEnchantedBonusCondition(unenchanted, new LevelBasedValue.Linear(enchantedBase, perLevel), looting);
    }

    public static class Block extends BlockLootSubProvider {
        HashSet<net.minecraft.world.level.block.Block> knownBlocks = new HashSet<>();
        private static final Set<Item> EXPLOSION_RESISTANT = Stream.of(
                        BlockRegistry.MITHRIL_ORE.get(),
                        BlockRegistry.MITHRIL_ORE_DEEPSLATE.get()
                )
                .map(ItemLike::asItem)
                .collect(Collectors.toSet());

        public Block(HolderLookup.Provider pRegistries) {
            super(EXPLOSION_RESISTANT, FeatureFlags.REGISTRY.allFlags(), pRegistries);
        }

        @Override
        protected void generate() {
            //TODO: when adding table, make sure to add the block to known blocks (#add does it automatically)
            this.add(BlockRegistry.MITHRIL_ORE.get(), p_249875_ -> this.createOreDrop(p_249875_, ItemRegistry.RAW_MITHRIL.get()));
            this.add(BlockRegistry.MITHRIL_ORE_DEEPSLATE.get(), p_249875_ -> this.createOreDrop(p_249875_, ItemRegistry.RAW_MITHRIL.get()));
            this.add(BlockRegistry.PORTAL_FRAME.get(), p_249875_ -> this.createSingleItemTable(ItemRegistry.PORTAL_FRAME_ITEM.get()));
            this.add(BlockRegistry.WISEWOOD_BOOKSHELF.get(), p_249875_ -> this.createSingleItemTable(ItemRegistry.WISEWOOD_BOOKSHELF_BLOCK_ITEM.get()));
            this.add(BlockRegistry.WISEWOOD_CHISELLED_BOOKSHELF.get(), p_249875_ -> this.createSingleItemTable(ItemRegistry.WISEWOOD_CHISELED_BOOKSHELF_BLOCK_ITEM.get()));
            this.add(BlockRegistry.BRAZIER_FIRE.get(), p_249875_ -> this.createSingleItemTable(ItemRegistry.BRAZIER_ITEM.get()));
            this.add(BlockRegistry.BRAZIER_SOUL.get(), p_249875_ -> this.createSingleItemTable(ItemRegistry.SOUL_BRAZIER_ITEM.get()));
            this.add(BlockRegistry.NETHER_BRICK_PILLAR.get(), p_249875_ -> this.createSingleItemTable(ItemRegistry.NETHER_BRICK_PILLAR_BLOCK_ITEM.get()));
            this.add(BlockRegistry.ALCHEMIST_CAULDRON.get(), block -> this.unconditionalSingleItemTable(block));
            this.add(BlockRegistry.ARCANE_ANVIL_BLOCK.get(), block -> this.unconditionalSingleItemTable(block));
            this.add(BlockRegistry.FIREFLY_JAR.get(), block -> this.unconditionalSingleItemTable(block));
            this.add(BlockRegistry.INSCRIPTION_TABLE_BLOCK.get(), block -> this.unconditionalSingleItemTable(block));
            this.add(BlockRegistry.PEDESTAL_BLOCK.get(), block -> this.unconditionalSingleItemTable(block));
            this.add(BlockRegistry.SCROLL_FORGE_BLOCK.get(), block -> this.unconditionalSingleItemTable(block));
                        this.add(BlockRegistry.TYROS_STATUE_BLOCK.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool()
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                            .setProperties(StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(AbstractStatueBlock.X_POS, 0)
                                    .hasProperty(AbstractStatueBlock.Y_POS, 0)
                                    .hasProperty(AbstractStatueBlock.Z_POS, 0)))
                    .add(LootItem.lootTableItem(block))));
            this.add(BlockRegistry.BLOOD_CAULDRON_BLOCK.get(), block -> this.unconditionalSingleItemTable(Items.CAULDRON));
            this.add(BlockRegistry.BOOK_STACK.get(), block -> this.createSingleItemTableWithSilkTouch(block, Items.BOOK, ConstantValue.exactly(3)));
            this.add(BlockRegistry.ARMOR_PILE_BLOCK.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool()
                    .add(LootItem.lootTableItem(Items.IRON_NUGGET)
                            .setWeight(3)
                            .apply(count(5, 13)))
                    .add(LootItem.lootTableItem(Items.GOLD_NUGGET)
                            .apply(count(5, 13)))));
            this.add(BlockRegistry.ICE_SPIDER_EGG.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool()
                    .when(this.hasSilkTouch())
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                            .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(IceSpiderEggBlock.EGG_FROSTED, false)))
                    .add(LootItem.lootTableItem(block))));
        }

        private LootTable.Builder unconditionalSingleItemTable(ItemLike item) {
            return LootTable.lootTable().withPool(LootPool.lootPool()
                    .add(LootItem.lootTableItem(item)));
        }

        @Override
        protected void add(net.minecraft.world.level.block.Block pBlock, Function<net.minecraft.world.level.block.Block, LootTable.Builder> pFactory) {
            knownBlocks.add(pBlock);
            super.add(pBlock, pFactory);
        }

        @Override
        protected Iterable<net.minecraft.world.level.block.Block> getKnownBlocks() {
            return knownBlocks;
        }
    }
}
