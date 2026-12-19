package io.redspace.ironsspellbooks.entity.spells.blood_needle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class BloodNeedleRenderer extends EntityRenderer<BloodNeedle, BloodNeedleRenderer.BloodNeedleRenderState> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/blood_needle/needle_5.png");

    public static class BloodNeedleRenderState extends EntityRenderState {
        public Vec3 motion = Vec3.ZERO;
        public float roll;
        public float scale = 1;
    }

    public BloodNeedleRenderer(Context context) { super(context); }

    @Override
    public BloodNeedleRenderState createRenderState() { return new BloodNeedleRenderState(); }

    @Override
    public void extractRenderState(BloodNeedle entity, BloodNeedleRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
        state.roll = entity.getZRot() + state.ageInTicks * 40;
        state.scale = entity.getScale();
    }

    @Override
    public void submit(BloodNeedleRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 motion = state.motion;
        float xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180F / (float)Math.PI)) - 90F);
        float yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180F / (float)Math.PI)) + 90F);
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(state.roll)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(45)));
        poseStack.scale(state.scale, state.scale, state.scale);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutoutCull(TEXTURE), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            float half = 1.25f;
            vertex(consumer, matrix, 0, -half, -half, 0, 1);
            vertex(consumer, matrix, 0, half, -half, 1, 1);
            vertex(consumer, matrix, 0, half, half, 1, 0);
            vertex(consumer, matrix, 0, -half, half, 0, 0);
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z, float u, float v) {
        consumer.addVertex(matrix, x, y, z).setColor(90, 0, 10, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0);
    }
}
