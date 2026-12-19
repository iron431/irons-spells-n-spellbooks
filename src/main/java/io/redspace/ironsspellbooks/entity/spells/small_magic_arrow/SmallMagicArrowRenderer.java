package io.redspace.ironsspellbooks.entity.spells.small_magic_arrow;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.spells.magic_arrow.MagicArrowRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class SmallMagicArrowRenderer extends EntityRenderer<SmallMagicArrow, SmallMagicArrowRenderer.ArrowRenderState> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/small_magic_arrow.png");
    public static class ArrowRenderState extends EntityRenderState {
        public Vec3 motion = Vec3.ZERO;
        public float shake;
    }
    public SmallMagicArrowRenderer(Context context) { super(context); }
    @Override public ArrowRenderState createRenderState() { return new ArrowRenderState(); }
    @Override public void extractRenderState(SmallMagicArrow entity, ArrowRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
        state.shake = entity.shakeTime - partialTick;
    }
    @Override public void submit(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 motion = state.motion;
        float xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180F / (float)Math.PI)) - 90F);
        float yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180F / (float)Math.PI)) + 90F);
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        if (state.shake > 0) poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-Mth.sin(state.shake * 3) * state.shake)));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TEXTURE),
                (pose, consumer) -> MagicArrowRenderer.renderArrow(pose, consumer, .05625f));
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
