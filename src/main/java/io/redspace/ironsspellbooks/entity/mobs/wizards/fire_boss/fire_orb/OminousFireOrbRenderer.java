package io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss.fire_orb;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.spells.acid_orb.AcidOrbRenderer;
import io.redspace.ironsspellbooks.entity.spells.fireball.FireballRenderer;
import io.redspace.ironsspellbooks.render.RenderSubmitUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;

public class OminousFireOrbRenderer extends EntityRenderer<OminousFireOrbEntity, OminousFireOrbRenderer.OrbRenderState> {
    private final ModelPart fireball;
    private final ModelPart outline;
    public static final Identifier BASE_TEXTURE = IronsSpellbooks.id("textures/entity/fireball/fireball_core_soul.png");
    public static final Identifier[] SWIRL_TEXTURES = {
            IronsSpellbooks.id("textures/entity/fireball/soul_swirl_0.png"), IronsSpellbooks.id("textures/entity/fireball/soul_swirl_1.png"),
            IronsSpellbooks.id("textures/entity/fireball/soul_swirl_2.png"), IronsSpellbooks.id("textures/entity/fireball/soul_swirl_3.png"),
            IronsSpellbooks.id("textures/entity/fireball/soul_swirl_4.png"), IronsSpellbooks.id("textures/entity/fireball/soul_swirl_5.png"),
            IronsSpellbooks.id("textures/entity/fireball/soul_swirl_6.png"), IronsSpellbooks.id("textures/entity/fireball/soul_swirl_7.png"),
            IronsSpellbooks.id("textures/entity/fireball/soul_swirl_8.png"), IronsSpellbooks.id("textures/entity/fireball/soul_swirl_9.png"),
            IronsSpellbooks.id("textures/entity/fireball/soul_swirl_10.png")
    };

    public static class OrbRenderState extends EntityRenderState {
        public int fuse;
        public int chargeTime;
        public float fuseProgress;
    }

    public OminousFireOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.fireball = context.bakeLayer(FireballRenderer.MODEL_LAYER_LOCATION).getChild("body");
        this.outline = context.bakeLayer(AcidOrbRenderer.MODEL_LAYER_LOCATION).getChild("swirl");
    }

    @Override
    public OrbRenderState createRenderState() { return new OrbRenderState(); }

    @Override
    public void extractRenderState(OminousFireOrbEntity entity, OrbRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.fuse = entity.getFuse();
        state.chargeTime = entity.getChargeTime();
        state.fuseProgress = entity.getFuseProgressTicks() + partialTick;
    }

    @Override
    public void submit(OrbRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float f = state.ageInTicks;
        float fusePercent = state.fuse > 0 ? Mth.clamp(state.fuseProgress / state.fuse, 0f, 1f) : 0f;
        float chargePercent = state.chargeTime > 0 ? Mth.clamp(f / state.chargeTime, 0f, 1f) : 0f;
        float swirlX = Mth.cos(.08f * f) * 180;
        float swirlY = Mth.sin(.08f * f) * 180;
        float swirlZ = Mth.cos(.08f * f + 5464) * 180;

        poseStack.pushPose();
        float scale = state.fuse > 0 ? Mth.lerp(fusePercent, 1f, 1.85f) : 1f;
        poseStack.translate(0, 2 + Mth.sin(f * .2f) * .1f, 0);
        poseStack.scale(scale * 1.2f, scale * 1.2f, scale * 1.2f);
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(swirlX)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(swirlY)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(swirlZ)));

        if (state.fuseProgress > 0) {
            RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(BASE_TEXTURE),
                    fireball, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        }
        if (state.fuse > 0 || state.chargeTime > 0) {
            float percent = f >= state.chargeTime ? fusePercent : 1f - chargePercent;
            float intensity = Mth.lerp(percent, .5f, 1.25f);
            float outlineScale = Mth.lerp(percent, .8f, 2.5f) + Mth.sin(f * intensity) * .4f * intensity;
            poseStack.scale(outlineScale, outlineScale, outlineScale);
            poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(swirlX)));
            poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(swirlY)));
            poseStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(swirlZ)));
            Identifier texture = SWIRL_TEXTURES[((int)f) % SWIRL_TEXTURES.length];
            RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(texture),
                    outline, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
