package io.redspace.ironsspellbooks.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;


public class WeatherCopperProcessor implements StructureProcessor {

    public static final MapCodec<WeatherCopperProcessor> CODEC = Codec.FLOAT.fieldOf("bias").xmap(WeatherCopperProcessor::new, obj -> obj.bias);
    float bias;

    public WeatherCopperProcessor(float bias) {
        this.bias = bias;
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(@Nonnull LevelReader level, @Nonnull BlockPos targetPosition, @Nonnull BlockPos referencePos, @Nonnull BlockPos templateRelativePos, @Nonnull StructureTemplate.StructureBlockInfo blockInfoGlobal, @Nonnull StructurePlaceSettings settings) {
        if (blockInfoGlobal.state().getBlock() instanceof WeatheringCopper copperBlock) {
            float f = Mth.lerp(Utils.random.nextFloat(), bias, 1);
            int weatherStage = (int) (f * 4);
            BlockState state = blockInfoGlobal.state();
            //IronsSpellbooks.LOGGER.debug("WeatherCopperProcessor.original state: {}", state.toString());
            for (int i = 0; i < weatherStage; i++) {
                var nextState = copperBlock.getNext(state);
                if (nextState.isPresent()) {
                    state = nextState.get().getBlock().withPropertiesOf(blockInfoGlobal.state());
                }
                //IronsSpellbooks.LOGGER.debug("WeatherCopperProcessor.nextState: {}", state.toString());
            }
            //IronsSpellbooks.LOGGER.debug("WeatherCopperProcessor.final state: {}", state.toString());

            return new StructureTemplate.StructureBlockInfo(blockInfoGlobal.pos(), state, blockInfoGlobal.nbt());
        }

        return blockInfoGlobal;
    }

    @Override
    public MapCodec<? extends StructureProcessor> codec() { return CODEC; }
}