package io.redspace.ironsspellbooks.block.statue.gargoyle_statue;

import com.mojang.serialization.MapCodec;
import io.redspace.ironslib.statue.block.statue_block.decorative.DecorativeStatueBlock;
import io.redspace.ironslib.statue.block.statue_block.decorative.DecorativeStatueBlockEntity;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import io.redspace.skillcasting.cast.CastContext;
import io.redspace.skillcasting.cast.CastEndReason;
import io.redspace.skillcasting.cast.CastSource;
import io.redspace.skillcasting.cast.CasterRef;
import io.redspace.skillcasting.cast.SkillcastingData;
import io.redspace.skillcasting.cast.SkillcastingManager;
import io.redspace.skillcasting.cooldown.CooldownManager;
import io.redspace.skillcasting.registry.SkillRegistry;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.resolver.FixedDirectionResolver;
import io.redspace.skillcasting.resolver.FixedPositionResolver;
import io.redspace.skillcasting.skill.AbstractSkill;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GargoyleStatueBlock extends DecorativeStatueBlock {
    public static final MapCodec<GargoyleStatueBlock> CODEC = simpleCodec(properties -> new GargoyleStatueBlock());
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private static final int SPELL_LEVEL = 5;
    private static final double BREATH_HEIGHT = 27 / 16d;
    private static final double SPARKS_HEIGHT = 23 / 16d;
    // outside the collision box, which would block the breath's line of sight
    private static final double MOUTH_FORWARD = 9.5 / 16d;

    public GargoyleStatueBlock() {
        super(1, 2, 1, BlockRegistry.GARGOYLE_STATUE_BLOCK_ENTITY);
        this.registerDefaultState(this.defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    protected void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Block neighborBlock, @NotNull BlockPos neighborPos, boolean movedByPiston) {
        if (state.getValue(Y_POS) > 0) {
            level.neighborChanged(pos.below(), this, pos);
            return;
        }
        boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
        if (powered == state.getValue(POWERED)) {
            return;
        }
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        if (powered) {
            onPowered(state, level, pos);
        }
    }

    private static void onPowered(BlockState state, Level level, BlockPos pos) {
        BlockEntity statue = level.getBlockEntity(pos);
        if (statue == null) {
            return;
        }
        CasterRef caster = CasterRef.block(statue);
        SkillcastingData data = caster.skillcastingData();
        if (data.isCasting()) {
            SkillcastingManager.cancelCast(caster, CastEndReason.INTERRUPTED);
            return;
        }
        // the rotation is the placer's yaw, and the face looks back at them
        Vec3 forward = Vec3.directionFromRotation(0, RotationSegment.convertToDegrees(state.getValue(ROTATION))).reverse();
        Vec3 belowMouth = Vec3.atBottomCenterOf(pos).add(forward.scale(MOUTH_FORWARD));
        Holder<AbstractSkill> fireBreath = SkillRegistry.holder(SpellRegistry.FIRE_BREATH_SPELL.get());
        if (data.cooldowns().isOnCooldown(fireBreath)) {
            Vec3 sparks = belowMouth.add(0, SPARKS_HEIGHT, 0);
            MagicManager.spawnParticles(level, ParticleHelper.FIERY_SPARKS, sparks.x, sparks.y, sparks.z, 5, 0, 0, 0, 0.125, false);
            level.levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, BlockPos.containing(sparks), 0);
            return;
        }
        CastContext context = SkillcastingManager.buildCastContext(caster, fireBreath, SPELL_LEVEL, CastSource.EMPTY);
        context.set(SkillcastingComponentTypes.POSITION_RESOLVER, new FixedPositionResolver(belowMouth.add(0, BREATH_HEIGHT, 0)));
        context.set(SkillcastingComponentTypes.DIRECTION_RESOLVER, new FixedDirectionResolver(forward));
        SkillcastingManager.initiateCast(caster, context);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        if (level.isClientSide || state.getValue(Y_POS) > 0) {
            return null;
        }
        return createTickerHelper(type, BlockRegistry.GARGOYLE_STATUE_BLOCK_ENTITY.get(), GargoyleStatueBlock::tickCooldown);
    }

    private static void tickCooldown(Level level, BlockPos pos, BlockState state, DecorativeStatueBlockEntity statue) {
        if (!SkillcastingData.has(statue)) {
            return;
        }
        CooldownManager cooldowns = SkillcastingData.get(statue).cooldowns();
        if (cooldowns.hasCooldownsActive()) {
            cooldowns.tick();
            statue.setChanged();
        }
    }
}
