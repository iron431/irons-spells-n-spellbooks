package io.redspace.ironsspellbooks.entity.spells.ice_tomb;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.render.RenderSubmitUtils;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public class IceTombRenderer extends EntityRenderer<IceTombEntity, IceTombRenderer.TombRenderState> {
    public static final Identifier NOCULL=IronsSpellbooks.id("textures/entity/ice_tomb/ice_tomb.png");
    public static final Identifier CULL=IronsSpellbooks.id("textures/entity/ice_tomb/ice_tomb_cull.png");
    private final ModelPart model;
    public static class TombRenderState extends EntityRenderState { public float xScale,yScale,yRot; }
    public IceTombRenderer(Context context){super(context);model=context.bakeLayer(IceTombModel.LAYER_LOCATION).getChild("model");}
    @Override public TombRenderState createRenderState(){return new TombRenderState();}
    @Override public void extractRenderState(IceTombEntity entity,TombRenderState state,float partialTick){
        super.extractRenderState(entity,state,partialTick);
        state.yRot=net.minecraft.util.Mth.lerp(partialTick,entity.yRotO,entity.getYRot()); state.xScale=entity.getBbWidth()/entity.getType().getDimensions().width();
        state.yScale=entity.getBbHeight()/entity.getType().getDimensions().height();
    }
    @Override public void submit(TombRenderState state,PoseStack poseStack,SubmitNodeCollector collector,CameraRenderState camera){
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-state.yRot)));
        poseStack.scale(state.xScale,-state.yScale,-state.xScale);
        poseStack.translate(0,-1.501,0);
        RenderSubmitUtils.submitPart(collector,poseStack,RenderTypes.entityTranslucent(NOCULL),model,state.lightCoords,OverlayTexture.NO_OVERLAY,-1);
        RenderSubmitUtils.submitPart(collector,poseStack,RenderTypes.entityTranslucentCull(CULL),model,state.lightCoords,OverlayTexture.NO_OVERLAY,-1);
        poseStack.popPose();
        super.submit(state,poseStack,collector,camera);
    }
    public static class IceTombModel {
        public static final ModelLayerLocation LAYER_LOCATION=new ModelLayerLocation(Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID,"ice_tomb"),"main");
        public static LayerDefinition createBodyLayer(){
            MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
            root.addOrReplaceChild("model",CubeListBuilder.create().texOffs(0,0).addBox(-8,-36,-8,16,36,16).texOffs(40,67).addBox(4,-9,4,6,9,6).texOffs(0,52).addBox(1,-24,-11,10,24,10).texOffs(64,0).addBox(-8,-36,-8,16,36,16,new CubeDeformation(-.01f)).texOffs(40,52).addBox(-10,-9,-10,6,9,6).texOffs(0,86).addBox(-11,-24,1,10,24,10),PartPose.offset(0,24,0));
            return LayerDefinition.create(mesh,128,128);
        }
    }
}
