package io.redspace.ironsspellbooks.entity.spells.lightning_lance;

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

public class LightningLanceRenderer extends EntityRenderer<LightningLanceProjectile, LightningLanceRenderer.LanceRenderState> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/lightning_lance/lightning_lance.png");
    public static class LanceRenderState extends EntityRenderState { public Vec3 motion = Vec3.ZERO; public int age; }
    public LightningLanceRenderer(Context context) { super(context); }
    @Override public LanceRenderState createRenderState() { return new LanceRenderState(); }
    @Override public void extractRenderState(LightningLanceProjectile entity, LanceRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
        state.age = entity.getAge();
    }
    @Override public void submit(LanceRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 motion = state.motion;
        float xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180F / (float)Math.PI)) - 90F);
        float yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180F / (float)Math.PI)) + 90F);
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        collector.submitCustomGeometry(poseStack, RenderTypes.energySwirl(TEXTURE, 0, 0), (pose, consumer) -> drawLance(pose, consumer, state.age));
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
    public static void renderModel(PoseStack poseStack, SubmitNodeCollector collector, float age) {
        collector.submitCustomGeometry(poseStack, RenderTypes.energySwirl(TEXTURE, 0, 0), (pose, consumer) -> drawLance(pose, consumer, (int) age));
    }

    private static void drawLance(PoseStack.Pose pose, VertexConsumer consumer, int age) {
        PoseStack stack = new PoseStack();
        stack.last().pose().set(pose.pose());
        stack.last().normal().set(pose.normal());
        Matrix4f matrix = stack.last().pose();
        int frameCount = 7;
        int frame = age % frameCount;
        float uvMin = frame / (float)frameCount;
        float uvMax = (frame + 1) / (float)frameCount;
        float halfWidth = 2, halfHeight = 1, angle = 50, fix = -.2f;
        stack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(angle)));
        quad(consumer, matrix, 0, -halfWidth, -halfHeight + fix, 0, uvMin, 1, uvMin, 0, uvMax, 0, uvMax, 1);
        stack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-angle)));
        stack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-angle)));
        quad(consumer, matrix, -halfWidth - fix, 0, -halfHeight, 0, uvMin, 1, uvMin, 0, uvMax, 0, uvMax, 1);
    }
    private static void quad(VertexConsumer c, Matrix4f m, float x, float y, float z, int ignored, float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3) {
        c.addVertex(m, x, y, z).setColor(255,255,255,255).setUv(u0,v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0,1,0);
        c.addVertex(m, x+4, y+4, z).setColor(255,255,255,255).setUv(u1,v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0,1,0);
        c.addVertex(m, x+4, y+4, z+2).setColor(255,255,255,255).setUv(u2,v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0,1,0);
        c.addVertex(m, x, y, z+2).setColor(255,255,255,255).setUv(u3,v3).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0,1,0);
    }
}
