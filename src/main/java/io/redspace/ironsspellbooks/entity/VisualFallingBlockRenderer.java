package io.redspace.ironsspellbooks.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.RenderShape;
public class VisualFallingBlockRenderer extends EntityRenderer<VisualFallingBlockEntity, VisualFallingBlockRenderer.State> {
    public static class State extends EntityRenderState {
        public final MovingBlockRenderState movingBlock = new MovingBlockRenderState();
    }

    public VisualFallingBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = .5f;
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(VisualFallingBlockEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        var blockState = entity.getBlockState();
        state.movingBlock.blockState = blockState;
        state.movingBlock.blockPos = BlockPos.containing(entity.getX(), entity.getBoundingBox().maxY, entity.getZ());
        state.movingBlock.randomSeedPos = entity.getStartPos();
        state.movingBlock.biome = entity.level().getBiome(state.movingBlock.blockPos);
        state.movingBlock.lightEngine = entity.level().getLightEngine();
        state.movingBlock.modelData = net.neoforged.neoforge.model.data.ModelData.EMPTY;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.movingBlock.blockState.getRenderShape() == RenderShape.MODEL) {
            poseStack.pushPose();
            poseStack.translate(-.5D, 0.0D, -.5D);
            collector.submitMovingBlock(poseStack, state.movingBlock, state.outlineColor);
            poseStack.popPose();
        }
        super.submit(state, poseStack, collector, camera);
    }
}
