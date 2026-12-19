package io.redspace.ironsspellbooks.entity.spells.black_hole;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class BlackHoleRenderer extends EntityRenderer<BlackHole, BlackHoleRenderer.BlackHoleRenderState> {
    private static final Identifier CENTER_TEXTURE = IronsSpellbooks.id("textures/entity/black_hole/black_hole.png");
    private static final Identifier BEAM_TEXTURE = IronsSpellbooks.id("textures/entity/black_hole/beam.png");

    public static class BlackHoleRenderState extends EntityRenderState {
        public float radius;
    }

    public BlackHoleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public BlackHoleRenderState createRenderState() {
        return new BlackHoleRenderState();
    }

    @Override
    public void extractRenderState(BlackHole entity, BlackHoleRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.radius = entity.getRadius();
    }

    @Override
    public void submit(BlackHoleRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float entityScale = state.boundingBoxWidth * .025f;
        Vec3 normalToCamera = camera.pos.subtract(state.x, state.y, state.z).normalize().scale(2);

        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight / 2, 0);
        poseStack.translate(normalToCamera.x, normalToCamera.y, normalToCamera.z);
        poseStack.scale(.5f * entityScale, .5f * entityScale, .5f * entityScale);
        poseStack.mulPose(new Matrix4f().rotation(camera.orientation));
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(90f)));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(CENTER_TEXTURE),
                (pose, buffer) -> drawCenter(buffer, pose.pose()));
        poseStack.popPose();

        float animationProgress = state.ageInTicks / 100.0F;
        float fadeProgress = .5f;
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight / 2, 0);
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(state.ageInTicks * 5 / Math.max(.01f, state.radius))));
        collector.submitCustomGeometry(poseStack, RenderTypes.energySwirl(BEAM_TEXTURE, 0, 0), (pose, buffer) -> {
            PoseStack beamStack = new PoseStack();
            beamStack.last().pose().set(pose.pose());
            beamStack.last().normal().set(pose.normal());
            RandomSource random = RandomSource.create(432L);
            float segments = Math.min(animationProgress, .8f);
            for (int i = 0; (float)i < (segments + segments * segments) / 2.0F * 40.0F; ++i) {
                beamStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F)));
                beamStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F)));
                beamStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F)));
                beamStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F)));
                beamStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F)));
                beamStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + animationProgress * 90.0F)));
                float size = (random.nextFloat() * 10.0F + 5.0F + fadeProgress * 5.0F) * entityScale * .4f;
                drawTriangle(buffer, beamStack.last().pose(), size);
            }
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void drawCenter(VertexConsumer consumer, Matrix4f matrix) {
        consumer.addVertex(matrix, 0, -3, -3).setColor(255, 255, 255, 255).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, 0, 3, -3).setColor(255, 255, 255, 255).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, 0, 3, 3).setColor(255, 255, 255, 255).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, 0, -3, 3).setColor(255, 255, 255, 255).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0f, 1f, 0f);
    }

    private static void drawTriangle(VertexConsumer consumer, Matrix4f matrix, float size) {
        consumer.addVertex(matrix, 0, 0, 0).setColor(255, 0, 255, 255).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, 0, 3 * size, -size).setColor(0, 0, 0, 0).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, 0, 3 * size, size).setColor(0, 0, 0, 0).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, 0, 0, 0).setColor(255, 0, 255, 255).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0f, 1f, 0f);
    }
}
