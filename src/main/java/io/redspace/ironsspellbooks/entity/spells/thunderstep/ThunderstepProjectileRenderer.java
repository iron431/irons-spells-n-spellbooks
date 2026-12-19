package io.redspace.ironsspellbooks.entity.spells.thunderstep;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.render.RenderHelper;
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

public class ThunderstepProjectileRenderer extends EntityRenderer<ThunderstepProjectile, EntityRenderState> {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "ball_lightning_model"), "main");
    private static final Identifier[] SWIRL_TEXTURES = {
            IronsSpellbooks.id("textures/entity/ball_lightning/ball_lightning_0.png"),
            IronsSpellbooks.id("textures/entity/ball_lightning/ball_lightning_1.png"),
            IronsSpellbooks.id("textures/entity/ball_lightning/ball_lightning_2.png"),
            IronsSpellbooks.id("textures/entity/ball_lightning/ball_lightning_3.png"),
            IronsSpellbooks.id("textures/entity/ball_lightning/ball_lightning_4.png")
    };
    private final ModelPart orb;

    public ThunderstepProjectileRenderer(Context context) {
        super(context);
        this.orb = context.bakeLayer(MODEL_LAYER_LOCATION).getChild("orb");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("orb", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 8, 8);
    }

    @Override
    public EntityRenderState createRenderState() { return new EntityRenderState(); }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight * .5f, 0);
        poseStack.scale(.2f, .2f, .2f);
        for (int i = 0; i < 3; i++) {
            poseStack.pushPose();
            float r = Mth.clamp(.25f + .25f * i, 0, 1);
            float g = Mth.clamp(.8f + .8f * i, 0, 1);
            float b = 1.0f;
            float f = state.ageInTicks + i * 777;
            float swirlX = Mth.cos(.065f * f) * 180;
            float swirlY = Mth.sin(.065f * f) * 180;
            float swirlZ = Mth.cos(.065f * f + 5464) * 180;
            float direction = (i % 2 == 0) ? 1 : -1;
            poseStack.rotateDegrees(Axis.XP, swirlX * direction);
            poseStack.rotateDegrees(Axis.YP, swirlY * direction);
            poseStack.rotateDegrees(Axis.ZP, swirlZ * direction);
            float scale = 2f - i * .2f;
            poseStack.scale(scale, scale, scale);
            int frame = (Mth.floor(state.ageInTicks) + i * i) % SWIRL_TEXTURES.length;
            RenderSubmitUtils.submitPart(collector, poseStack, RenderHelper.CustomerRenderType.magic(SWIRL_TEXTURES[frame]),
                    orb, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, RenderHelper.colorf(r, g, b));
            poseStack.popPose();
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
