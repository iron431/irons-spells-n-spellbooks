package io.redspace.ironsspellbooks.block.portal_frame;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.entity.spells.portal.PortalRenderer;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class PortalFrameRenderer implements BlockEntityRenderer<PortalFrameBlockEntity, PortalFrameRenderer.State> {
    public static class State extends BlockEntityRenderState {
        public boolean connected;
        public boolean upper;
        public Direction facing = Direction.NORTH;
        public PortalRenderer.PortalType portalType = PortalRenderer.NORMAL;
        public int color = -1;
        public int animationTick;
    }

    public PortalFrameRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(PortalFrameBlockEntity blockEntity, State state, float partialTick,
                                   Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPosition, breakProgress);
        state.connected = blockEntity.clientIsConnected;
        state.upper = blockEntity.getBlockState().getValue(PortalFrameBlock.HALF) == DoubleBlockHalf.UPPER;
        state.facing = blockEntity.getBlockState().getValue(PortalFrameBlock.FACING);
        state.portalType = blockEntity.getBlockState().is(BlockRegistry.POCKET_PORTAL_FRAME)
                ? PortalRenderer.POCKET_DIMENSION : PortalRenderer.NORMAL;
        state.color = blockEntity.getColor();
        state.animationTick = blockEntity.getLevel() == null ? 0 : (int) blockEntity.getLevel().getGameTime();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.connected || state.upper) return;
        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);

        Vec3 direction = new Vec3(state.facing.getStepX(), 0, state.facing.getStepZ()).scale(-(6.5 / 16f));
        poseStack.translate(direction.x, 0, direction.z);
        if (state.facing == Direction.EAST || state.facing == Direction.WEST) {
            poseStack.rotate(Axis.YP, (float)(Math.PI / 2));
        }
        PortalRenderer.renderPortal(state.portalType, poseStack, collector, state.animationTick, false, state.color);
        poseStack.popPose();
    }
}
