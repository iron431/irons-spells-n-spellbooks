package io.redspace.ironsspellbooks.entity.spells.gust;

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
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class GustRenderer extends EntityRenderer<GustCollider, GustRenderer.State> {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "gust_model"), "main");
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/trident_riptide.png");
    private final ModelPart body;

    public static class State extends EntityRenderState {
        public float yaw;
        public float pitch;
    }

    public GustRenderer(Context context) {
        super(context);
        this.body = context.bakeLayer(MODEL_LAYER_LOCATION).getChild("body");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8, -16, -8, 16, 32, 16), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(GustCollider entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = -entity.getYRot() - 180.0f;
        state.pitch = -entity.getXRot() - 90.0f;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight * .5f, 0);
        poseStack.rotateDegrees(Axis.YP, state.yaw);
        poseStack.rotateDegrees(Axis.XP, state.pitch);
        poseStack.scale(.25f, .25f, .25f);
        float f = state.ageInTicks;
        float scale = Mth.lerp(Mth.clamp(f / 6f, 0, 1), 1, 2.3f);
        int color = ARGB.color((int)((1f - f / 10f) * 255), 255, 255, 255);
        for (int i = 0; i < 3; i++) {
            poseStack.rotateDegrees(Axis.YP, f * 10);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0, scale - 1, 0);
            RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityTranslucent(TEXTURE), body,
                    state.lightCoords, OverlayTexture.NO_OVERLAY, color);
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
