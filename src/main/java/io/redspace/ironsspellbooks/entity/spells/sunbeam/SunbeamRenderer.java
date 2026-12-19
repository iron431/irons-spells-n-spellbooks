package io.redspace.ironsspellbooks.entity.spells.sunbeam;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.render.SpellRenderingHelper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class SunbeamRenderer extends EntityRenderer<SunbeamEntity, SunbeamRenderer.State> {
    public static class State extends EntityRenderState {
        public float radius;
        public float yMin;
        public float uvMin;
        public float uvMax;
        public float warmup;
    }

    public SunbeamRenderer(Context context) { super(context); }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(SunbeamEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        float deltaTicks = entity.tickCount + partialTick;
        float deltaUV = -deltaTicks % 10;
        state.uvMax = Mth.frac(deltaUV * .2f - Mth.floor(deltaUV * .1f));
        state.uvMin = -1.0f + state.uvMax;
        float warmup = deltaTicks / SunbeamEntity.WARMUP_TIME;
        state.warmup = warmup * warmup;
        state.radius = Mth.clampedLerp(2.5f, .005f, state.warmup);
        state.yMin = entity.onGround() ? 0 : Utils.findRelativeGroundLevel(entity.level(), entity.position(), 8) - (float)entity.getY();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float halfRadius = state.radius * .5f;
        float quarterRadius = halfRadius * .5f;
        int light = LightCoordsUtil.FULL_BRIGHT;
        float outerR = Mth.clamp(.8f * state.warmup, 0, 1);
        float outerG = Mth.clamp(.8f * state.warmup * state.warmup, 0, 1);
        float outerB = Mth.clamp(.5f * state.warmup * state.warmup, 0, 1);
        float innerR = Mth.clamp(state.warmup, 0, 1);
        float innerG = Mth.clamp(.85f * state.warmup, 0, 1);
        float innerB = Mth.clamp(.7f * state.warmup * state.warmup, 0, 1);

        poseStack.pushPose();
        for (int i = 0; i < 4; i++) {
            collector.submitCustomGeometry(poseStack, RenderTypes.energySwirl(SpellRenderingHelper.BEACON, 0, 0),
                    (pose, consumer) -> {
                        Matrix4f matrix = pose.pose();
                        drawQuad(consumer, matrix, -halfRadius, state.yMin, 250, state.uvMin, state.uvMax, outerR, outerG, outerB, light);
                        drawQuad(consumer, matrix, -quarterRadius, state.yMin, 250, state.uvMin, state.uvMax, innerR, innerG, innerB, light);
                    });
            poseStack.rotateDegrees(Axis.YP, 90);
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void drawQuad(VertexConsumer consumer, Matrix4f matrix, float halfWidth, float yMin,
                                 float yMax, float uvMin, float uvMax, float r, float g, float b, int light) {
        vertex(consumer, matrix, halfWidth, yMin, -halfWidth, 0, uvMin, r, g, b, light);
        vertex(consumer, matrix, halfWidth, yMin, halfWidth, 1, uvMin, r, g, b, light);
        vertex(consumer, matrix, halfWidth, yMax, halfWidth, 1, uvMax, r, g, b, light);
        vertex(consumer, matrix, halfWidth, yMax, -halfWidth, 0, uvMax, r, g, b, light);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z,
                               float u, float v, float r, float g, float b, int light) {
        consumer.addVertex(matrix, x, y, z).setColor(r, g, b, 1)
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
    }
}
