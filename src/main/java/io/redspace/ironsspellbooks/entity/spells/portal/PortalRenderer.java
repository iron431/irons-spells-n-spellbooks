package io.redspace.ironsspellbooks.entity.spells.portal;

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
import net.minecraft.world.entity.Entity;

public class PortalRenderer<T extends Entity> extends EntityRenderer<T, PortalRenderer.State> {
    public record PortalType(Identifier baseLocation, boolean hasSquare, boolean hasColor) {
        public Identifier getTextureLocation(boolean square, int color) {
            Identifier location = baseLocation.withSuffix(hasSquare && square ? "_square" : "_round");
            if (hasColor && color != -1) location = location.withSuffix("_color");
            return location.withSuffix(".png");
        }
        public Identifier getTextureLocation(boolean square) { return getTextureLocation(square, -1); }
        public Identifier getTextureLocation() { return getTextureLocation(false, -1); }
    }

    public static class State extends EntityRenderState {
        public PortalType portalType;
        public int animationTick;
        public int color = -1;
        public float yaw;
    }

    public static final PortalType NORMAL = new PortalType(IronsSpellbooks.id("textures/entity/portal/portal"), true, true);
    public static final PortalType POCKET_DIMENSION = new PortalType(IronsSpellbooks.id("textures/entity/portal/pocket_dimension_portal"), true, false);
    public static final PortalType BLOOD = new PortalType(IronsSpellbooks.id("textures/entity/portal/blood_portal"), false, false);

    private final PortalType portalType;

    public PortalRenderer(Context context, PortalType portalType) {
        super(context);
        this.portalType = portalType;
    }
    public PortalRenderer(Context context) { this(context, NORMAL); }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.portalType = getPortalType(entity);
        state.animationTick = entity.tickCount;
        state.color = -1;
        state.yaw = entity.getYRot();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -state.yaw);
        renderPortal(state.portalType, poseStack, collector, state.animationTick, true, state.color);
        poseStack.popPose();
    }

    protected PortalType getPortalType(T entity) { return portalType; }

    public static void renderPortal(PortalType type, PoseStack poseStack, SubmitNodeCollector collector,
                                    int animationTick, boolean round, int color) {
        poseStack.pushPose();
        poseStack.scale(0.0625f, 0.0625f, 0.0625f);
        Identifier texture = type.getTextureLocation(!round, color);
        int frame = (animationTick / 2) % 10;
        float u0 = frame / 10.0f;
        float u1 = (frame + 1) / 10.0f;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(texture), (pose, buffer) -> {
            vertex(pose, buffer, -8, 0, 0, u0, 0, color);
            vertex(pose, buffer, 8, 0, 0, u1, 0, color);
            vertex(pose, buffer, 8, 32, 0, u1, 1, color);
            vertex(pose, buffer, -8, 32, 0, u0, 1, color);
        });
        poseStack.popPose();
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z,
                               float u, float v, int color) {
        int rgb = color == -1 ? 0xFFFFFF : color;
        consumer.addVertex(pose, x, y, z)
                .setColor((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 100)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT)
                .setNormal(pose, 0, 0, 1);
    }

}
