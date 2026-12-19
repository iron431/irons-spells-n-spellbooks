package io.redspace.ironsspellbooks.block;

import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class BloodCauldronBlock extends LayeredCauldronBlock {

    public BloodCauldronBlock() {
        super(Biome.Precipitation.NONE, getInteractionMap(), io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("blood_cauldron", Properties.ofFullCopy(Blocks.CAULDRON)));
    }

    @Override
    protected void entityInside(BlockState blockState, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (entity.tickCount % 20 == 0) {
            attemptCookEntity(blockState, level, pos, entity, () -> {
                level.setBlockAndUpdate(pos, blockState.cycle(LayeredCauldronBlock.LEVEL));
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            });
        }

        super.entityInside(blockState, level, pos, entity, effectApplier, isPrecise);
    }

    public static void attemptCookEntity(BlockState blockState, Level level, BlockPos pos, Entity entity, CookExecution execution) {
        if (level.isClientSide()) {
            return;
        }
        if (!CampfireBlock.isLitCampfire(level.getBlockState(pos.below()))) {
            return;
        }
        if (!(level.getBlockState(pos).getBlock() instanceof AbstractCauldronBlock cauldron)) {
            return;
        }
        if (entity instanceof LivingEntity livingEntity &&
                livingEntity.getBoundingBox().intersects(cauldron.defaultBlockState().getInteractionShape(level, pos).bounds().move(pos)) &&
                (level instanceof net.minecraft.server.level.ServerLevel serverLevel && hurtServerAndReturnTrue(livingEntity, serverLevel)) &&
                !livingEntity.getType().builtInRegistryHolder().is(ModTags.CANT_PRODUCE_BLOOD)) {
            MagicManager.spawnParticles(level, ParticleHelper.BLOOD, entity.getX(), entity.getY() + entity.getBbHeight() / 2, entity.getZ(), 20, .05, .05, .05, .1, false);
            if (Utils.random.nextDouble() <= .5 && !isCauldronFull(blockState)) {
                execution.execute();
            }
        }
    }

    private static boolean hurtServerAndReturnTrue(LivingEntity entity, net.minecraft.server.level.ServerLevel level) {
        entity.hurtServer(level, DamageSources.get(level, ISSDamageTypes.CAULDRON), 2);
        return true;
    }
    private static boolean isCauldronFull(BlockState blockState) {
        if (!blockState.hasProperty(LEVEL))
            return false;
        else return blockState.getValue(LayeredCauldronBlock.LEVEL) == 3;
    }

    public static CauldronInteraction.Dispatcher getInteractionMap() {
        var map = new CauldronInteraction.Dispatcher();

        // Take Blood
        map.put(Items.GLASS_BOTTLE, (blockState, level, blockPos, player, hand, itemStack) -> {
            if (!level.isClientSide()) {
                Item item = itemStack.getItem();
                player.setItemInHand(hand, ItemUtils.createFilledResult(itemStack, player, new ItemStack(ItemRegistry.BLOOD_VIAL.get())));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(item));
                LayeredCauldronBlock.lowerFillLevel(blockState, level, blockPos);
                level.playSound(null, blockPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PICKUP, blockPos);
            }

            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        });

        return map;
    }

    /**
     * this is just a runnable
     */
    @Deprecated(forRemoval = true)
    public interface CookExecution {
        void execute();
    }
}
