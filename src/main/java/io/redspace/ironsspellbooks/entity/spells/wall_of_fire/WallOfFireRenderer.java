package io.redspace.ironsspellbooks.entity.spells.wall_of_fire;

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
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class WallOfFireRenderer extends EntityRenderer<WallOfFireEntity, WallOfFireRenderer.State> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/block/fire_0.png");

    public static class State extends EntityRenderState {
        public Vec3[] points = new Vec3[0];
        public int tick;
    }

    public WallOfFireRenderer(Context context) { super(context); }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(WallOfFireEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        Vec3 origin = entity.position();
        state.points = new Vec3[entity.subEntities.length];
        for (int i = 0; i < entity.subEntities.length; i++) {
            state.points[i] = entity.subEntities[i].position().subtract(origin);
        }
        state.tick = entity.tickCount;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.points.length > 1) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TEXTURE),
                    (pose, consumer) -> drawWall(state, pose, consumer));
        }
        super.submit(state, poseStack, collector, camera);
    }

    private static void drawWall(State state, PoseStack.Pose pose, VertexConsumer consumer) {
        PoseStack stack = new PoseStack();
        stack.last().pose().set(pose.pose());
        stack.last().normal().set(pose.normal());
        for (int i = 0; i < state.points.length - 1; i++) {
            Vec3 start = state.points[i];
            Vec3 end = state.points[i + 1];
            int frame = (state.tick + i * 87) % 32;
            float uvStep = 1 / 32.0f;
            float uvY = frame * uvStep;
            Matrix4f matrix = stack.last().pose();
            quad(consumer, matrix, start, end, 0, uvY, uvStep);
            stack.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees(180)));
            quad(consumer, stack.last().pose(), start, end, 0, uvY, uvStep);
            stack.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees(-180)));
        }
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix, Vec3 start, Vec3 end,
                             float uvX, float uvY, float uvStep) {
        float height = 3;
        vertex(consumer, matrix, start, 0, uvY + uvStep);
        vertex(consumer, matrix, new Vec3(start.x, start.y + height, start.z), 0, uvY);
        vertex(consumer, matrix, new Vec3(end.x, end.y + height, end.z), 1, uvY);
        vertex(consumer, matrix, end, 1, uvY + uvStep);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Vec3 point, float u, float v) {
        consumer.addVertex(matrix, (float)point.x, (float)point.y, (float)point.z).setColor(255,255,255,255)
                .setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0,1,0);
    }
}
