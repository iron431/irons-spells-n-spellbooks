package io.redspace.ironsspellbooks.entity.spells.echoing_strikes;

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
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class EchoingMagicArrowRenderer extends EntityRenderer<EchoingArrowProjectile, EchoingMagicArrowRenderer.ArrowRenderState> {
    private static final float MODEL_SCALE = .065f;
    private static final net.minecraft.resources.Identifier TEXTURE = IronsSpellbooks.id("textures/entity/magic_arrow.png");

    public static class ArrowRenderState extends EntityRenderState {
        public Vec3 motion = Vec3.ZERO;
        public boolean visible;
    }

    public EchoingMagicArrowRenderer(Context context) { super(context); }
    @Override public ArrowRenderState createRenderState() { return new ArrowRenderState(); }
    @Override public void extractRenderState(EchoingArrowProjectile entity, ArrowRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
        state.visible = entity.tickCount >= EchoingArrowProjectile.SPAWN_DELAY;
    }
    @Override public void submit(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.visible) return;
        Vec3 motion = state.motion;
        float xRot = -((float)(net.minecraft.util.Mth.atan2(motion.horizontalDistance(), motion.y) * (180F / (float)Math.PI)) - 90F);
        float yRot = -((float)(net.minecraft.util.Mth.atan2(motion.z, motion.x) * (180F / (float)Math.PI)) + 90F);
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TEXTURE),
                (pose, consumer) -> MagicArrowRenderer.renderArrow(pose, consumer, MODEL_SCALE));
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
