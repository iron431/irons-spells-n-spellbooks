package io.redspace.ironsspellbooks.entity.spells.magma_ball;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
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
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class MagmaBallRenderer extends EntityRenderer<FireBomb, MagmaBallRenderer.MagmaRenderState> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/fireball/magma.png");
    public static final Identifier[] SWIRL_TEXTURES = {
            IronsSpellbooks.id("textures/entity/fireball/swirl_0.png"), IronsSpellbooks.id("textures/entity/fireball/swirl_1.png"),
            IronsSpellbooks.id("textures/entity/fireball/swirl_2.png"), IronsSpellbooks.id("textures/entity/fireball/swirl_3.png"),
            IronsSpellbooks.id("textures/entity/fireball/swirl_4.png"), IronsSpellbooks.id("textures/entity/fireball/swirl_5.png"),
            IronsSpellbooks.id("textures/entity/fireball/swirl_6.png"), IronsSpellbooks.id("textures/entity/fireball/swirl_7.png"),
            IronsSpellbooks.id("textures/entity/fireball/swirl_8.png"), IronsSpellbooks.id("textures/entity/fireball/swirl_9.png"),
            IronsSpellbooks.id("textures/entity/fireball/swirl_10.png")
    };
    private final ModelPart orb;
    private final ModelPart swirl;

    public static class MagmaRenderState extends EntityRenderState { public Vec3 motion = Vec3.ZERO; }

    public MagmaBallRenderer(Context context) {
        super(context);
        ModelPart root = context.bakeLayer(AcidOrbRenderer.MODEL_LAYER_LOCATION);
        this.orb = root.getChild("orb");
        this.swirl = root.getChild("swirl");
    }

    @Override public MagmaRenderState createRenderState() { return new MagmaRenderState(); }
    @Override public void extractRenderState(FireBomb entity, MagmaRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
    }

    @Override
    public void submit(MagmaRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 motion = state.motion;
        float xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180F / (float)Math.PI)) - 90F);
        float yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180F / (float)Math.PI)) + 90F);
        float f = state.ageInTicks;
        float sx = Mth.cos(.08f * f) * 130;
        float sy = Mth.sin(.08f * f) * 130;
        float sz = Mth.cos(.08f * f + 5464) * 130;
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight * .5f, 0);
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(sx)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(sy)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(sz)));
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(TEXTURE), orb, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(sx)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(sy)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(sz)));
        poseStack.scale(1.15f, 1.15f, 1.15f);
        Identifier swirlTexture = SWIRL_TEXTURES[((int)state.ageInTicks) % SWIRL_TEXTURES.length];
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(swirlTexture), swirl, state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
