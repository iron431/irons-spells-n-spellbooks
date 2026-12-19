package io.redspace.ironsspellbooks.block.portal_frame;

import com.mojang.serialization.MapCodec;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class PortalFrameBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    protected static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
    protected static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape WEST_AABB = Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape EAST_AABB = Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);

    protected static final VoxelShape LOWER_SOUTH_COLLIDER_AABB = Shapes.join(SOUTH_AABB, Block.box(1.0, 0.0, 0.0, 15.0, 16.0, 3.0), BooleanOp.ONLY_FIRST);//Shapes.join(Shapes.join(SOUTH_AABB, Block.box(1.0, 0.0, 0.0, 15.0, 16.0, 3.0), BooleanOp.ONLY_FIRST), Block.box(1.0, 0.0, 0.1, 15.0, 16.0, 2.0), BooleanOp.OR);
    protected static final VoxelShape LOWER_NORTH_COLLIDER_AABB = Shapes.join(NORTH_AABB, Block.box(1.0, 0.0, 13.0, 15.0, 16.0, 16.0), BooleanOp.ONLY_FIRST);//Shapes.join(Shapes.join(NORTH_AABB, Block.box(1.0, 0.0, 13.0, 15.0, 16.0, 16.0), BooleanOp.ONLY_FIRST), Block.box(1.0, 0.0, 14.0, 15.0, 16.0, 15.0), BooleanOp.OR);
    protected static final VoxelShape LOWER_WEST_COLLIDER_AABB = Shapes.join(WEST_AABB, Block.box(13.0, 0.0, 1.0, 16.0, 16.0, 15.0), BooleanOp.ONLY_FIRST);//Shapes.join(Shapes.join(WEST_AABB, Block.box(13.0, 0.0, 1.0, 16.0, 16.0, 15.0), BooleanOp.ONLY_FIRST), Block.box(14.0, 0.0, 1.0, 15.0, 16.0, 15.0), BooleanOp.OR);
    protected static final VoxelShape LOWER_EAST_COLLIDER_AABB = Shapes.join(EAST_AABB, Block.box(0.0, 0.0, 1.0, 3.0, 16.0, 15.0), BooleanOp.ONLY_FIRST);//Shapes.join(Shapes.join(EAST_AABB, Block.box(0.0, 0.0, 1.0, 3.0, 16.0, 15.0), BooleanOp.ONLY_FIRST), Block.box(1.0, 0.0, 1.0, 2.0, 16.0, 15.0), BooleanOp.OR);

    protected static final VoxelShape UPPER_SOUTH_COLLIDER_AABB = Shapes.join(LOWER_SOUTH_COLLIDER_AABB, Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 3.0), BooleanOp.OR);
    protected static final VoxelShape UPPER_NORTH_COLLIDER_AABB = Shapes.join(LOWER_NORTH_COLLIDER_AABB, Block.box(0.0, 15.0, 13.0, 16.0, 16.0, 16.0), BooleanOp.OR);
    protected static final VoxelShape UPPER_WEST_COLLIDER_AABB = Shapes.join(LOWER_WEST_COLLIDER_AABB, Block.box(13.0, 15.0, 0.0, 16.0, 16.0, 16.0), BooleanOp.OR);
    protected static final VoxelShape UPPER_EAST_COLLIDER_AABB = Shapes.join(LOWER_EAST_COLLIDER_AABB, Block.box(0.0, 15.0, 0.0, 3.0, 16.0, 16.0), BooleanOp.OR);


    public PortalFrameBlock() {
        this(io.redspace.ironsspellbooks.util.BlockRegistrationProperties.withId("portal_frame", Properties.of().noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos, box) -> false).pushReaction(PushReaction.IGNORE_ENTITY).sound(SoundType.COPPER_GRATE).strength(10, 6)));
    }

    public PortalFrameBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        return createTicker(pLevel, pBlockEntityType, BlockRegistry.PORTAL_FRAME_BLOCK_ENTITY.get());
    }

    @javax.annotation.Nullable
    protected static <T extends BlockEntity> BlockEntityTicker<T> createTicker(Level pLevel, BlockEntityType<T> pServerType, BlockEntityType<? extends PortalFrameBlockEntity> pClientType) {
        return pLevel.isClientSide() ? null : createTickerHelper(pServerType, pClientType, PortalFrameBlockEntity::serverTick);
    }


    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        var half = state.getValue(HALF);
        BlockPos requiredNeighborPos = pos.relative(half.getDirectionToOther());
        if (!level.getBlockState(requiredNeighborPos).is(this)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction horizontalDir = context.getHorizontalDirection();
        var facing = horizontalDir.getOpposite();
        BlockPos blockPos = context.getClickedPos();
        var bottom = context.getClickedFace() != Direction.DOWN;
        BlockPos blockPos2 = bottom ? blockPos.above() : blockPos.below();
        Level level = context.getLevel();
        if (level.getBlockState(blockPos2).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(blockPos2)) {
            return this.defaultBlockState().setValue(FACING, facing).setValue(HALF, bottom ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER);
        }
        return null;
    }

    public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @javax.annotation.Nullable LivingEntity pPlacer, ItemStack pStack) {
        super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
        if (!pLevel.isClientSide()) {
            var half = pState.getValue(HALF);
            var facing = pState.getValue(FACING);
            BlockPos blockpos = pPos.relative(half.getDirectionToOther());
            pLevel.setBlock(blockpos, pState.setValue(HALF, half.getOtherHalf()).setValue(FACING, facing), 3);
            pLevel.sendBlockUpdated(pPos, pState, pState, Block.UPDATE_ALL);
            pState.updateNeighbourShapes(pLevel, pPos, 3);
            if (pPlacer != null && pLevel.getBlockEntity(pPos) instanceof PortalFrameBlockEntity portalFrameBlockEntity) {
                portalFrameBlockEntity.setOwnerUUID(pPlacer.getUUID());
            }
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        Direction direction = pState.getValue(FACING);
        return switch (direction) {
            case NORTH -> NORTH_AABB;
            case SOUTH -> SOUTH_AABB;
            case WEST -> WEST_AABB;
            default -> EAST_AABB;
        };
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        Direction direction = pState.getValue(FACING);
        boolean lower = pState.getValue(HALF).equals(DoubleBlockHalf.LOWER);
        return switch (direction) {
            case NORTH -> lower ? LOWER_NORTH_COLLIDER_AABB : UPPER_NORTH_COLLIDER_AABB;
            case SOUTH -> lower ? LOWER_SOUTH_COLLIDER_AABB : UPPER_SOUTH_COLLIDER_AABB;
            case WEST -> lower ? LOWER_WEST_COLLIDER_AABB : UPPER_WEST_COLLIDER_AABB;
            default -> lower ? LOWER_EAST_COLLIDER_AABB : UPPER_EAST_COLLIDER_AABB;
        };
    }


    @Override
    protected void entityInside(BlockState pState, Level pLevel, BlockPos pPos, Entity pEntity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (!pEntity.level().isClientSide()) {
            VoxelShape voxelshape = pState.getShape(pLevel, pPos, CollisionContext.of(pEntity));
            VoxelShape voxelshape1 = voxelshape.move((double) pPos.getX(), (double) pPos.getY(), (double) pPos.getZ());
            if (pEntity.getBoundingBox().intersects(voxelshape1.bounds())) {
                pLevel.getBlockEntity(pPos, BlockRegistry.PORTAL_FRAME_BLOCK_ENTITY.get()).ifPresent(tile -> tile.setActive()/*tile.teleport(pEntity)*/);
            }
        }
    }

    public boolean canTeleport(Entity entity) {
        return true;
    }

    @Override
    public InteractionResult useItemOn(ItemStack pStack, BlockState state, Level pLevel, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (pStack.getItem() instanceof DyeItem dyeItem) {
            var portal = pLevel.getBlockEntity(pos, BlockRegistry.PORTAL_FRAME_BLOCK_ENTITY.get());
            if (portal.isPresent()) {
                PortalFrameBlockEntity tile = portal.get();
                DyeColor dyeColor = pStack.get(DataComponents.DYE);
                if (dyeColor == null) return InteractionResult.PASS;
                int color = dyeColor.getTextureDiffuseColor();
                if (tile.isPortalConnected() && tile.getColor() != color) {
                    if (!ServerConfigs.PORTAL_FRAME_RESTRICT_DYE.get() || tile.getOwnerUUID() == null || player.getUUID().equals(tile.getOwnerUUID())) {
                        if (!player.getAbilities().instabuild) {
                            pStack.shrink(1);
                        }
                        tile.setColor(color);
                        return InteractionResult.SUCCESS;
                    } else {
                        if (player instanceof ServerPlayer serverPlayer) {
                            serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("ui.irons_spellbooks.portal_dye_failure").withStyle(ChatFormatting.RED)));
                        }
                    }
                }
            }
        }
        return super.useItemOn(pStack, state, pLevel, pos, player, hand, hit);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new PortalFrameBlockEntity(pPos, pState);
    }

    // Suppress the default loot path so the Portal Frame is emitted exactly once
    // by playerDestroy, and never when broken in Creative mode.
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of();
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack destroyedWith) {
        super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);
        if (!player.getAbilities().instabuild) {
            Block.popResource(level, pos, new ItemStack(this));
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (level.getBlockEntity(pos) instanceof PortalFrameBlockEntity portalFrame) portalFrame.breakPortalConnection();
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }



    @Override
    public RenderShape getRenderShape(BlockState blockState) {
        if (blockState.getValue(HALF).equals(DoubleBlockHalf.LOWER))
            return RenderShape.MODEL;
        else
            return RenderShape.INVISIBLE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState pState, Rotation pRotation) {
        return pState.setValue(FACING, pRotation.rotate(pState.getValue(FACING)));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState pState, Mirror pMirror) {
        return pState.rotate(pMirror.getRotation(pState.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }
}
