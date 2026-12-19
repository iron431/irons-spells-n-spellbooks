package io.redspace.ironsspellbooks.entity.spells.magic_arrow;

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
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class MagicArrowRenderer extends EntityRenderer<MagicArrowProjectile, MagicArrowRenderer.ArrowRenderState> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/magic_arrow.png");
    public static class ArrowRenderState extends EntityRenderState { public Vec3 motion = Vec3.ZERO; }
    public MagicArrowRenderer(Context context) { super(context); }
    @Override public ArrowRenderState createRenderState() { return new ArrowRenderState(); }
    @Override public void extractRenderState(MagicArrowProjectile entity, ArrowRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
    }
    @Override public void submit(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 m = state.motion;
        float xRot = -((float)(Mth.atan2(m.horizontalDistance(), m.y) * (180F / (float)Math.PI)) - 90F);
        float yRot = -((float)(Mth.atan2(m.z, m.x) * (180F / (float)Math.PI)) + 90F);
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TEXTURE), (pose, consumer) -> renderArrow(pose, consumer, .13f));
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
    public static void renderArrow(PoseStack.Pose pose, VertexConsumer consumer, float scale) {
        PoseStack stack = new PoseStack();
        stack.last().pose().set(pose.pose());
        stack.last().normal().set(pose.normal());
        stack.scale(scale, scale, scale);
        stack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(90)));
        stack.translate(-2, 0, 0);
        Matrix4f matrix = stack.last().pose();
        for (int i = 0; i < 4; i++) {
            stack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(90)));
            vertex(consumer, matrix, -8, -2, 0, 0, 0);
            vertex(consumer, matrix, 8, -2, 0, .5f, 0);
            vertex(consumer, matrix, 8, 2, 0, .5f, .15625f);
            vertex(consumer, matrix, -8, 2, 0, 0, .15625f);
        }
    }
    private static void vertex(VertexConsumer consumer, Matrix4f matrix, int x, int y, int z, float u, float v) {
        consumer.addVertex(matrix, x, y, z).setColor(200, 200, 200, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0, 1, 0);
    }
}
