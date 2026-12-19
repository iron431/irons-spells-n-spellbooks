package io.redspace.ironsspellbooks.entity.spells.poison_arrow;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.spells.magic_arrow.MagicArrowRenderer;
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

public class PoisonArrowRenderer extends EntityRenderer<PoisonArrow, PoisonArrowRenderer.ArrowRenderState> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/arrow.png");
    public static class ArrowRenderState extends EntityRenderState { public Vec3 motion = Vec3.ZERO; public float shake; }
    public PoisonArrowRenderer(Context context) { super(context); }
    @Override public ArrowRenderState createRenderState() { return new ArrowRenderState(); }
    @Override public void extractRenderState(PoisonArrow entity, ArrowRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
        state.shake = entity.shakeTime - partialTick;
    }
    @Override public void submit(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 m = state.motion;
        float xRot = -((float)(Mth.atan2(m.horizontalDistance(), m.y) * (180F / (float)Math.PI)) - 90F);
        float yRot = -((float)(Mth.atan2(m.z, m.x) * (180F / (float)Math.PI)) + 90F);
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        if (state.shake > 0) poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-Mth.sin(state.shake * 3) * state.shake)));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutoutCull(TEXTURE), (pose, consumer) -> MagicArrowRenderer.renderArrow(pose, consumer, .125f));
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
