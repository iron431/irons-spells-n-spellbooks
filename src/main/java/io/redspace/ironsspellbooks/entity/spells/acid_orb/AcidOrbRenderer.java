package io.redspace.ironsspellbooks.entity.spells.acid_orb;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.render.RenderSubmitUtils;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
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

public class AcidOrbRenderer extends EntityRenderer<AcidOrb, AcidOrbRenderer.AcidOrbRenderState> {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(IronsSpellbooks.id("acid_orb_model"), "main");
    private static final Identifier ORB_TEXTURE = IronsSpellbooks.id("textures/entity/acid_orb/acid_orb.png");
    private static final Identifier[] SWIRL_TEXTURES = {
            IronsSpellbooks.id("textures/entity/acid_orb/swirl_0.png"), IronsSpellbooks.id("textures/entity/acid_orb/swirl_1.png"),
            IronsSpellbooks.id("textures/entity/acid_orb/swirl_2.png"), IronsSpellbooks.id("textures/entity/acid_orb/swirl_3.png"),
            IronsSpellbooks.id("textures/entity/acid_orb/swirl_4.png"), IronsSpellbooks.id("textures/entity/acid_orb/swirl_5.png"),
            IronsSpellbooks.id("textures/entity/acid_orb/swirl_6.png"), IronsSpellbooks.id("textures/entity/acid_orb/swirl_7.png"),
            IronsSpellbooks.id("textures/entity/acid_orb/swirl_8.png"), IronsSpellbooks.id("textures/entity/acid_orb/swirl_9.png"),
            IronsSpellbooks.id("textures/entity/acid_orb/swirl_10.png")
    };
    private final ModelPart orb;
    private final ModelPart swirl;

    public static class AcidOrbRenderState extends EntityRenderState {
        public Vec3 motion = Vec3.ZERO;
    }

    public AcidOrbRenderer(Context context) {
        super(context);
        ModelPart root = context.bakeLayer(MODEL_LAYER_LOCATION);
        this.orb = root.getChild("orb");
        this.swirl = root.getChild("swirl");
    }

    @Override
    public AcidOrbRenderState createRenderState() { return new AcidOrbRenderState(); }

    @Override
    public void extractRenderState(AcidOrb entity, AcidOrbRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("orb", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -4, 8, 8, 8), PartPose.ZERO);
        root.addOrReplaceChild("swirl", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -4, 8, 8, 8), PartPose.ZERO);
        return LayerDefinition.create(mesh, 8, 8);
    }

    @Override
    public void submit(AcidOrbRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 motion = state.motion;
        float xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180F / (float)Math.PI)) - 90F);
        float yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180F / (float)Math.PI)) + 90F);
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight * .5f, 0);
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(ORB_TEXTURE), orb, state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        float f = state.ageInTicks;
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(Mth.cos(.08f * f) * 180)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(Mth.sin(.08f * f) * 180)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(Mth.cos(.08f * f + 5464) * 180)));
        poseStack.scale(1.15f, 1.15f, 1.15f);
        Identifier swirlTexture = SWIRL_TEXTURES[((int)state.ageInTicks / 2) % SWIRL_TEXTURES.length];
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(swirlTexture), swirl, state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
