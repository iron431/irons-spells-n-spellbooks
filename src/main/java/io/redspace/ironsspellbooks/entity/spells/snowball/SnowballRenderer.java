package io.redspace.ironsspellbooks.entity.spells.snowball;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.entity.spells.acid_orb.AcidOrbRenderer;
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
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SnowballRenderer extends EntityRenderer<AbstractMagicProjectile, SnowballRenderer.State> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/block/snow.png");
    private final ModelPart orb;

    public static class State extends EntityRenderState {
        public float xRot;
        public float yRot;
        public float swirlX;
        public float swirlY;
        public float swirlZ;
    }

    public SnowballRenderer(Context context) {
        super(context);
        this.orb = context.bakeLayer(AcidOrbRenderer.MODEL_LAYER_LOCATION).getChild("orb");
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(AbstractMagicProjectile entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        Vec3 motion = entity.deltaMovementOld.add(entity.getDeltaMovement().subtract(entity.deltaMovementOld).scale(partialTick));
        state.xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180.0 / Math.PI)) - 90.0F);
        state.yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180.0 / Math.PI)) + 90.0F);
        float age = entity.tickCount + partialTick;
        state.swirlX = Mth.cos(.08f * age) * 130;
        state.swirlY = Mth.sin(.08f * age) * 130;
        state.swirlZ = Mth.cos(.08f * age + 5464) * 130;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight * .5f, 0);
        poseStack.rotateDegrees(Axis.YP, state.yRot);
        poseStack.rotateDegrees(Axis.XP, state.xRot);
        poseStack.rotateDegrees(Axis.XP, state.swirlX);
        poseStack.rotateDegrees(Axis.YP, state.swirlY);
        poseStack.rotateDegrees(Axis.ZP, state.swirlZ);
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutout(TEXTURE, false), orb,
                state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
