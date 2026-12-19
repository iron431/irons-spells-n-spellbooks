package io.redspace.ironsspellbooks.block.statue.tyros_statue;

import io.redspace.ironslib.statue.block.statue_block.decorative.DecorativeStatueBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.neoforged.neoforge.event.EventHooks;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Tyros' 2x4x2 statue: treat the multiblock as one breakable/drop object. */
public class TyrosStatueBlock extends DecorativeStatueBlock {
    public TyrosStatueBlock(Properties properties, Holder<BlockEntityType<? extends BlockEntity>> type) {
        super(properties, 2, 4, 2, type);
    }

    // Match vanilla stone mining exactly: hand speed, every pickaxe tier,
    // haste/mining fatigue and harvest checks all use the real stone state.
    @Override
    protected float getDestroyProgress(@NotNull BlockState state, @NotNull Player player,
                                       @NotNull BlockGetter level, @NotNull BlockPos pos) {
        BlockState stone = Blocks.STONE.defaultBlockState();
        float destroySpeed = stone.getDestroySpeed(level, pos);
        if (destroySpeed == -1.0F) {
            return 0.0F;
        }

        int modifier = EventHooks.doPlayerHarvestCheck(player, stone, level, pos) ? 30 : 100;
        return player.getDestroySpeed(stone, pos) / destroySpeed / (float) modifier;
    }

    // Every segment belongs to the same 2x4x2 object. Suppress vanilla loot
    // for all segments; playerDestroy below emits the single Survival item.
    @Override
    public List<ItemStack> getDrops(@NotNull BlockState state, @NotNull LootParams.Builder params) {
        return List.of();
    }

    @Override
    public void playerDestroy(@NotNull ServerLevel level, @NotNull ServerPlayer player,
                              @NotNull BlockPos pos, @NotNull BlockState state,
                              @Nullable BlockEntity blockEntity, @NotNull ItemStack destroyedWith) {
        player.awardStat(Stats.BLOCK_MINED.get(this));
        player.causeFoodExhaustion(0.005F);
        if (!player.getAbilities().instabuild) {
            Block.popResource(level, pos, new ItemStack(this));
        }
    }
}
