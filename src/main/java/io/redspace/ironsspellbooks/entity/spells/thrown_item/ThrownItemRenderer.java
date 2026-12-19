package io.redspace.ironsspellbooks.entity.spells.thrown_item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class ThrownItemRenderer extends EntityRenderer<ThrownItemProjectile, ThrownItemRenderer.State> {
    public static class State extends EntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public float xRot;
        public float yRot;
        public float spin;
        public float scale = 1;
    }

    public ThrownItemRenderer(Context context) { super(context); }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(ThrownItemProjectile entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        Vec3 motion = entity.deltaMovementOld.add(entity.getDeltaMovement().subtract(entity.deltaMovementOld).scale(partialTick));
        state.xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180.0 / Math.PI)) - 90.0F);
        state.yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180.0 / Math.PI)) + 90.0F);
        state.spin = (entity.tickCount + partialTick) * 36.0F;
        state.scale = entity.getScale();
        var item = entity.getThrownItem();
        if (item.isEmpty()) item = Items.STONE.getDefaultInstance();
        Minecraft.getInstance().getItemModelResolver().updateForNonLiving(state.item, item, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, state.yRot);
        poseStack.rotateDegrees(Axis.XP, state.xRot - state.spin);
        poseStack.scale(state.scale, state.scale, state.scale);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
