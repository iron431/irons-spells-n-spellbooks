package io.redspace.ironsspellbooks.entity.spells.ray_of_frost;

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
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class RayOfFrostRenderer extends EntityRenderer<RayOfFrostVisualEntity, RayOfFrostRenderer.RayRenderState> {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(IronsSpellbooks.id("ray_of_frost_model"), "main");
    private static final Identifier TEXTURE_CORE = IronsSpellbooks.id("textures/entity/ray_of_frost/core.png");
    private static final Identifier TEXTURE_OVERLAY = IronsSpellbooks.id("textures/entity/ray_of_frost/overlay.png");
    private final ModelPart body;
    public static class RayRenderState extends EntityRenderState { public float distance,xRot,yRot; }
    public RayOfFrostRenderer(Context context) { super(context); this.body = context.bakeLayer(MODEL_LAYER_LOCATION).getChild("body"); }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().texOffs(0,0).addBox(-8,-16,-8,16,32,16), PartPose.ZERO);
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public RayRenderState createRenderState() { return new RayRenderState(); }
    @Override public void extractRenderState(RayOfFrostVisualEntity entity, RayRenderState state, float partialTick) {
        super.extractRenderState(entity,state,partialTick); state.distance=entity.distance; state.xRot=net.minecraft.util.Mth.lerp(partialTick,entity.xRotO,entity.getXRot()); state.yRot=net.minecraft.util.Mth.lerp(partialTick,entity.yRotO,entity.getYRot());
    }
    @Override protected boolean affectedByCulling(RayOfFrostVisualEntity entity) { return false; }
    @Override public void submit(RayRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float lifetime=RayOfFrostVisualEntity.lifetime, scalar=.25f, length=32*scalar*scalar, f=state.ageInTicks;
        float alpha=Mth.clamp(1f-f/lifetime,0,1);
        poseStack.pushPose();
        poseStack.translate(0,state.boundingBoxHeight*.5f,0);
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-state.yRot-180)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-state.xRot-90)));
        poseStack.scale(scalar,scalar,scalar);
        for(float i=0;i<state.distance*4;i+=length){
            poseStack.translate(0,length,0);
            float overlayExpansion=Mth.clampedLerp(1.2f,0,f/lifetime);
            poseStack.pushPose();
            poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(f*5)));
            poseStack.scale(overlayExpansion,1,overlayExpansion);
            poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(45)));
            RenderSubmitUtils.submitPart(collector,poseStack,RenderTypes.energySwirl(TEXTURE_OVERLAY,0,0),body,LightCoordsUtil.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,ARGB.color((int)(alpha*255),255,255,255));
            poseStack.popPose();
            float coreExpansion=Mth.clampedLerp(1,0,f/(lifetime-8));
            poseStack.pushPose();
            poseStack.scale(coreExpansion,1,coreExpansion);
            poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(f*-10)));
            RenderSubmitUtils.submitPart(collector,poseStack,RenderTypes.energySwirl(TEXTURE_CORE,0,0),body,LightCoordsUtil.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,-1);
            poseStack.popPose();
        }
        poseStack.popPose();
        super.submit(state,poseStack,collector,camera);
    }
}
