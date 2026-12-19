package io.redspace.ironsspellbooks.entity.spells.target_area;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.render.SpellRenderingHelper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class TargetAreaRenderer extends EntityRenderer<TargetedAreaEntity, TargetAreaRenderer.State> {
    private int fadeTick = -1;

    public static class State extends EntityRenderState {
        public float radius;
        public float[] heights = new float[6];
        public float red;
        public float green;
        public float blue;
        public float alpha = 1.0f;
    }

    public TargetAreaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(TargetedAreaEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.radius = entity.getRadius();
        Vector4f color = new Vector4f(entity.getColor(), 1.0f);
        state.red = color.x();
        state.green = color.y();
        state.blue = color.z();
        float entityY = (float)state.y;
        int maxStepUp = (int)(entity.getBbHeight() * 4);
        for (int i = 0; i < 6; i++) {
            int degrees = i * 60;
            float x = state.radius * Mth.cos(degrees * Mth.DEG_TO_RAD);
            float z = state.radius * Mth.sin(degrees * Mth.DEG_TO_RAD);
            Vec3 initialPos = new Vec3(state.x + x, entityY + entity.getBbHeight(), state.z + z);
            float groundY = Utils.findRelativeGroundLevel(entity.level(), initialPos, maxStepUp);
            if (Math.abs(groundY - (initialPos.y + maxStepUp)) < .1f) {
                groundY = entityY;
            }
            state.heights[i] = (groundY - entityY) * .5f;
        }
        if (entity.isFading()) {
            if (fadeTick < 0) fadeTick = entity.tickCount;
            state.alpha = Mth.clampedLerp(1, 0, (entity.tickCount + partialTick - fadeTick) / 10f);
        } else {
            fadeTick = -1;
            state.alpha = 1;
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        collector.submitCustomGeometry(poseStack, RenderTypes.energySwirl(SpellRenderingHelper.SOLID, 0, 0),
                (pose, consumer) -> renderArea(state, pose, consumer));
        super.submit(state, poseStack, collector, camera);
    }

    private static void renderArea(State state, PoseStack.Pose pose, VertexConsumer consumer) {
        Matrix4f matrix = pose.pose();
        float radius = state.radius;
        int segments = (int)(5 * radius + 9);
        float angle = 2 * Mth.PI / segments;
        for (int i = 0; i < segments; i++) {
            float theta = angle * i;
            float theta2 = angle * (i + 1);
            float x1 = radius * Mth.cos(theta);
            float x2 = radius * Mth.cos(theta2);
            float z1 = radius * Mth.sin(theta);
            float z2 = radius * Mth.sin(theta2);
            int degrees = (int)(theta * Mth.RAD_TO_DEG);
            int degrees2 = (int)(theta2 * Mth.RAD_TO_DEG);
            int index = (degrees / 60) % 6;
            float min = state.heights[index];
            float max = state.heights[(index + 1) % 6];
            float f1 = ((theta * Mth.RAD_TO_DEG) % 60) / 60f;
            float f2 = ((theta2 * Mth.RAD_TO_DEG) % 60) / 60f;
            float y1 = Mth.lerp(f1, min, max);
            if (f2 < f1) {
                min = max;
                max = state.heights[(index + 2) % 6];
            }
            float y2 = Mth.lerp(f2, min, max);
            float alpha = state.alpha;
            int light = state.lightCoords;
            vertex(consumer, matrix, x2, y2 - .6f, z2, 0, 1, state.red * alpha, state.green * alpha, state.blue * alpha, light);
            vertex(consumer, matrix, x2, y2 + .6f, z2, 0, 0, 0, 0, 0, light);
            vertex(consumer, matrix, x1, y1 + .6f, z1, 1, 0, 0, 0, 0, light);
            vertex(consumer, matrix, x1, y1 - .6f, z1, 1, 1, state.red * alpha, state.green * alpha, state.blue * alpha, light);
        }
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z,
                               float u, float v, float r, float g, float b, int light) {
        consumer.addVertex(matrix, x, y, z).setColor(r, g, b, 1)
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
    }
}
