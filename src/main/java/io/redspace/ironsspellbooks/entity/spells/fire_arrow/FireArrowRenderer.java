package io.redspace.ironsspellbooks.entity.spells.fire_arrow;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.render.RenderHelper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class FireArrowRenderer extends EntityRenderer<AbstractMagicProjectile, FireArrowRenderer.State> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/fire_arrow.png");

    public static class State extends EntityRenderState {
        public float xRot;
        public float yRot;
    }

    public FireArrowRenderer(Context context) {
        super(context);
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(AbstractMagicProjectile entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        Vec3 motion = entity.deltaMovementOld.add(entity.getDeltaMovement().subtract(entity.deltaMovementOld).scale(partialTick));
        state.xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180.0 / Math.PI)) - 90.0f);
        state.yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180.0 / Math.PI)) + 90.0f);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight * .5f, 0);
        poseStack.rotateDegrees(Axis.YP, state.yRot);
        poseStack.rotateDegrees(Axis.XP, state.xRot);
        poseStack.scale(.13f, .13f, .13f);
        poseStack.rotateDegrees(Axis.YP, 90);
        poseStack.translate(-2, 0, 0);
        collector.submitCustomGeometry(poseStack, RenderHelper.CustomerRenderType.magic(TEXTURE), (pose, consumer) -> {
            PoseStack local = new PoseStack();
            local.last().pose().set(pose.pose());
            local.last().normal().set(pose.normal());
            for (int j = 0; j < 4; ++j) {
                local.rotateDegrees(Axis.XP, 90);
                PoseStack.Pose current = local.last();
                Matrix4f matrix = current.pose();
                Matrix3f normals = current.normal();
                vertex(matrix, normals, consumer, -8, -2, 0, 0, 0, 0, 1, 0, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
                vertex(matrix, normals, consumer, 8, -2, 0, .5f, 0, 0, 1, 0, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
                vertex(matrix, normals, consumer, 8, 2, 0, .5f, .15625f, 0, 1, 0, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
                vertex(matrix, normals, consumer, -8, 2, 0, 0, .15625f, 0, 1, 0, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
            }
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    public static void vertex(Matrix4f matrix, Matrix3f normals, VertexConsumer consumer,
                              int x, int y, int z, float u, float v, int nx, int ny, int nz, int light) {
        consumer.addVertex(matrix, (float)x, (float)y, (float)z).setColor(200, 200, 200, 255)
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal((float)nx, (float)nz, (float)ny);
    }

    public static Identifier getTextureLocation() { return TEXTURE; }
}
