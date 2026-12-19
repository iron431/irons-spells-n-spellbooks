package io.redspace.ironsspellbooks.entity.spells.blood_slash;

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
import org.joml.Matrix4f;

public class BloodSlashRenderer extends EntityRenderer<BloodSlashProjectile, BloodSlashRenderer.BloodSlashRenderState> {
    private static final Identifier[] TEXTURES = {
            Identifier.withDefaultNamespace("textures/particle/sweep_0.png"), Identifier.withDefaultNamespace("textures/particle/sweep_1.png"),
            Identifier.withDefaultNamespace("textures/particle/sweep_2.png"), Identifier.withDefaultNamespace("textures/particle/sweep_3.png"),
            Identifier.withDefaultNamespace("textures/particle/sweep_4.png"), Identifier.withDefaultNamespace("textures/particle/sweep_5.png"),
            Identifier.withDefaultNamespace("textures/particle/sweep_6.png"), Identifier.withDefaultNamespace("textures/particle/sweep_7.png")
    };

    public static class BloodSlashRenderState extends EntityRenderState {
        public float xRot;
        public float yRot;
        public float width;
        public int animationSeed;
    }

    public BloodSlashRenderer(Context context) { super(context); }
    @Override public BloodSlashRenderState createRenderState() { return new BloodSlashRenderState(); }
    @Override public void extractRenderState(BloodSlashProjectile entity, BloodSlashRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        state.yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        state.width = entity.getBbWidth();
        state.animationSeed = entity.animationSeed;
    }
    @Override public void submit(BloodSlashRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(state.yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-state.xRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(((state.animationSeed % 30) - 15) * Mth.sin(state.ageInTicks * .015f))));
        submitSlash(collector, poseStack, state.width, 4, ((int)state.ageInTicks / 6) % TEXTURES.length);
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-15)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(-10)));
        submitSlash(collector, poseStack, state.width, 4, ((int)state.ageInTicks / 6 + 4) % TEXTURES.length);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
    private static void submitSlash(SubmitNodeCollector collector, PoseStack poseStack, float width, float y, int frame) {
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutoutCull(TEXTURES[frame]), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            float half = width * .5f;
            vertex(consumer, matrix, -half, -.1f, -half, 0, 1);
            vertex(consumer, matrix, half, -.1f, -half, 1, 1);
            vertex(consumer, matrix, half, -.1f, half, 1, 0);
            vertex(consumer, matrix, -half, -.1f, half, 0, 0);
        });
    }
    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z, float u, float v) {
        consumer.addVertex(matrix, x, y, z).setColor(90, 0, 10, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0, 1, 0);
    }
}
