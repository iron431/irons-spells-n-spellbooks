package io.redspace.ironsspellbooks.block.pedestal;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class PedestalRenderer implements BlockEntityRenderer<PedestalTile, PedestalRenderer.State> {
    public static class State extends BlockEntityRenderState {
        @Nullable public ItemStackRenderState item;
        public boolean weapon;
        public float rotation;
    }

    private final ItemModelResolver itemModelResolver;

    public PedestalRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(PedestalTile tile, State state, float partialTick, Vec3 cameraPosition,
                                   net.minecraft.client.renderer.feature.ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        ItemStack stack = tile.getHeldItem();
        state.item = null;
        if (!stack.isEmpty()) {
            state.item = new ItemStackRenderState();
            itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, tile.getLevel(), null,
                    (int) tile.getBlockPos().asLong());
            state.weapon = stack.has(DataComponents.WEAPON) || stack.has(DataComponents.TOOL);
            state.rotation = (tile.getLevel() == null ? 0 : tile.getLevel().getGameTime()) * 2 + partialTick;
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item == null || state.item.isEmpty()) return;
        poseStack.pushPose();
        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.rotateDegrees(Axis.YP, state.rotation);
        if (state.weapon) poseStack.rotateDegrees(Axis.ZP, -45);
        poseStack.scale(0.65f, 0.65f, 0.65f);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
