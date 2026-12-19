package io.redspace.ironsspellbooks.entity.spells.devour_jaw;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.render.RenderSubmitUtils;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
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
import org.joml.Matrix4f;

public class DevourJawRenderer extends EntityRenderer<DevourJaw, DevourJawRenderer.JawRenderState> {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(IronsSpellbooks.id("devour_jaw"), "main");
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/devour_jaw.png");
    private final ModelPart base, upperJaw, lowerJaw;
    public static class JawRenderState extends EntityRenderState {
        public int waitTime, warmupTime;
        public float yRot;
    }
    public DevourJawRenderer(EntityRendererProvider.Context context) {
        super(context);
        ModelPart root = context.bakeLayer(MODEL_LAYER_LOCATION);
        base = root.getChild("base");
        upperJaw = root.getChild("upper_jaw");
        lowerJaw = root.getChild("lower_jaw");
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 4.0F, 10.0F), PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("upper_jaw", CubeListBuilder.create().texOffs(0, 14).addBox(-4.0F, -8.0F, -2.0F, 8.0F, 8.0F, 4.0F), PartPose.offset(0.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("lower_jaw", CubeListBuilder.create().texOffs(24, 14).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 8.0F, 4.0F), PartPose.offset(0.0F, 16.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }
    @Override public JawRenderState createRenderState() { return new JawRenderState(); }
    @Override public void extractRenderState(DevourJaw entity, JawRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = entity.getYRot();
        state.waitTime = entity.waitTime;
        state.warmupTime = entity.warmupTime;
    }
    @Override public void submit(JawRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.ageInTicks < state.waitTime) return;
        float time = state.ageInTicks - state.waitTime;
        float interval = Math.max(1, state.warmupTime - state.waitTime);
        float f = Mth.clamp(time / interval, 0, 1);
        f = 1 - f * f * f * f;
        upperJaw.zRot = (float)Math.PI - f * .35f * (float)Math.PI;
        lowerJaw.zRot = (float)Math.PI + f * .35f * (float)Math.PI;
        float f2 = .5f * Mth.cos(.5f * Mth.PI * (time / interval - 1)) + .5f;
        f2 *= f2;
        upperJaw.y = -18f * f2 + 16f;
        lowerJaw.y = upperJaw.y;
        base.y = upperJaw.y;
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-state.yRot)));
        poseStack.scale(-1, -1, 1);
        poseStack.scale(1.85f, 1.85f, 1.85f);
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(TEXTURE), base, state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(TEXTURE), upperJaw, state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(TEXTURE), lowerJaw, state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
