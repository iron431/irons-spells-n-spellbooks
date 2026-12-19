package io.redspace.ironsspellbooks.entity.spells.electrocute;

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
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class ElectrocuteRenderer extends EntityRenderer<ElectrocuteProjectile, ElectrocuteRenderer.ElectrocuteRenderState> {
    private static final Identifier SOLID = IronsSpellbooks.id("textures/entity/electric_beams/solid.png");

    public static class ElectrocuteRenderState extends EntityRenderState {
        public List<Vec3> segments = List.of();
        public float ownerYaw;
        public float ownerPitch;
        public boolean valid;
    }

    public ElectrocuteRenderer(Context context) { super(context); }

    @Override
    public ElectrocuteRenderState createRenderState() { return new ElectrocuteRenderState(); }

    @Override
    public void extractRenderState(ElectrocuteProjectile entity, ElectrocuteRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        var owner = entity.getOwner();
        state.valid = owner != null;
        if (owner != null) {
            state.ownerYaw = owner.getYRot();
            state.ownerPitch = owner.getXRot();
            state.segments = new ArrayList<>(entity.getBeamCache());
        } else {
            state.segments = List.of();
        }
    }

    @Override
    public void submit(ElectrocuteRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.valid || state.segments.size() < 2) return;
        poseStack.pushPose();
        poseStack.translate(0, state.eyeHeight * .5f, 0);
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-state.ownerYaw)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(state.ownerPitch)));
        poseStack.translate(0, 0, .1);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(SOLID),
                (pose, buffer) -> drawSegments(state.segments, pose.pose(), buffer, .3f, .3f, 0, 156, 255, 30));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(SOLID),
                (pose, buffer) -> drawSegments(state.segments, pose.pose(), buffer, .06f, .06f, 255, 255, 255, 255));
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void drawSegments(List<Vec3> segments, Matrix4f matrix, VertexConsumer consumer,
                                     float width, float height, int r, int g, int b, int a) {
        for (int i = 0; i < segments.size() - 1; i += 2) {
            Vec3 from = segments.get(i);
            Vec3 to = segments.get(i + 1);
            drawQuad(from.subtract(0, height * .5f, 0), to.subtract(0, height * .5f, 0), width, matrix, consumer, r, g, b, a);
            drawQuad(from.add(0, height * .5f, 0), to.add(0, height * .5f, 0), width, matrix, consumer, r, g, b, a);
            drawQuad(from.subtract(width * .5f, 0, 0), to.subtract(width * .5f, 0, 0), height, matrix, consumer, r, g, b, a);
            drawQuad(from.add(width * .5f, 0, 0), to.add(width * .5f, 0, 0), height, matrix, consumer, r, g, b, a);
        }
    }

    private static void drawQuad(Vec3 from, Vec3 to, float width, Matrix4f matrix, VertexConsumer consumer,
                                 int r, int g, int b, int a) {
        float half = width * .5f;
        consumer.addVertex(matrix, (float)from.x - half, (float)from.y - half, (float)from.z).setColor(r, g, b, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0, 1, 0);
        consumer.addVertex(matrix, (float)from.x + half, (float)from.y + half, (float)from.z).setColor(r, g, b, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0, 1, 0);
        consumer.addVertex(matrix, (float)to.x + half, (float)to.y + half, (float)to.z).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0, 1, 0);
        consumer.addVertex(matrix, (float)to.x - half, (float)to.y - half, (float)to.z).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(240).setNormal(0, 1, 0);
    }
}
