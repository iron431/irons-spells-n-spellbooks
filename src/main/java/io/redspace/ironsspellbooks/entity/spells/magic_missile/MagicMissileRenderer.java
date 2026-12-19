package io.redspace.ironsspellbooks.entity.spells.magic_missile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.spells.fireball.FireballRenderer;
import io.redspace.ironsspellbooks.render.RenderHelper;
import io.redspace.ironsspellbooks.render.RenderSubmitUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class MagicMissileRenderer extends EntityRenderer<MagicMissileProjectile, MagicMissileRenderer.MissileRenderState> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/magic_missile/magic_missile.png");
    private static final Identifier FLARE = IronsSpellbooks.id("textures/entity/lens_flare.png");
    private final ModelPart body;

    public static class MissileRenderState extends EntityRenderState { public Vec3 motion = Vec3.ZERO; }

    public MagicMissileRenderer(Context context) {
        super(context);
        this.body = context.bakeLayer(FireballRenderer.MODEL_LAYER_LOCATION).getChild("body");
    }

    @Override public MissileRenderState createRenderState() { return new MissileRenderState(); }
    @Override public void extractRenderState(MagicMissileProjectile entity, MissileRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
    }

    @Override
    public void submit(MissileRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 motion = state.motion;
        float xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180F / (float)Math.PI)) - 90F);
        float yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180F / (float)Math.PI)) + 90F);
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        poseStack.scale(.35f, .35f, .35f);
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.energySwirl(TEXTURE, 0, 0), body,
                LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, RenderHelper.colorf(.8f, .8f, .8f));
        poseStack.popPose();

        float f = state.ageInTicks;
        float scale = .5f + Mth.sin(f) * .125f;
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(new Matrix4f().rotation(camera.orientation));
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(90)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(f * 15)));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(FLARE), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            vertex(consumer, matrix, 0, -1, -1, 0, 1);
            vertex(consumer, matrix, 0, 1, -1, 0, 0);
            vertex(consumer, matrix, 0, 1, 1, 1, 0);
            vertex(consumer, matrix, 0, -1, 1, 1, 1);
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z, float u, float v) {
        consumer.addVertex(matrix, x, y, z).setColor(255, 180, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0);
    }
}
