package io.redspace.ironsspellbooks.entity.spells.ice_spike;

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

public class IceSpikeRenderer extends EntityRenderer<IceSpikeEntity, IceSpikeRenderer.SpikeRenderState> {
    private final ModelPart bottom, middle, top;
    public static class SpikeRenderState extends EntityRenderState {
        public float spikeSize, positionOffset, xRot, yRot;
        public boolean visible;
    }
    public IceSpikeRenderer(Context context) {
        super(context);
        ModelPart root=context.bakeLayer(IceSpikeModel.LAYER_LOCATION);
        bottom=root.getChild("bottom"); middle=root.getChild("middle"); top=root.getChild("top");
    }
    @Override public SpikeRenderState createRenderState(){return new SpikeRenderState();}
    @Override public void extractRenderState(IceSpikeEntity entity,SpikeRenderState state,float partialTick){
        super.extractRenderState(entity,state,partialTick);
        state.spikeSize=entity.getSpikeSize(); state.positionOffset=entity.getPositionOffset(partialTick); state.xRot=net.minecraft.util.Mth.lerp(partialTick,entity.xRotO,entity.getXRot()); state.yRot=net.minecraft.util.Mth.lerp(partialTick,entity.yRotO,entity.getYRot());
        state.visible=entity.tickCount>=entity.getWaitTime();
    }
    @Override public void submit(SpikeRenderState state,PoseStack poseStack,SubmitNodeCollector collector,CameraRenderState camera){
        if(!state.visible)return;
        top.visible=false; bottom.visible=false;
        int ypos=26;
        if(state.spikeSize>=3){bottom.visible=true;ypos-=26;bottom.y=ypos;}
        ypos-=22; middle.y=ypos;
        if(state.spikeSize>=2){top.visible=true;ypos-=22;top.y=ypos;}
        float scale=(state.spikeSize-1)*.25f+1;
        poseStack.pushPose();
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-state.yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(state.xRot)));
        poseStack.scale(1,-1,1); poseStack.scale(scale,scale,scale);
        poseStack.translate(0,-state.positionOffset*(22+22+24)/16f,0);
        Identifier texture=IronsSpellbooks.id("textures/entity/ice_spike.png");
        RenderSubmitUtils.submitPart(collector,poseStack,RenderTypes.entityCutoutCull(texture),bottom,state.lightCoords,OverlayTexture.NO_OVERLAY,-1);
        RenderSubmitUtils.submitPart(collector,poseStack,RenderTypes.entityCutoutCull(texture),middle,state.lightCoords,OverlayTexture.NO_OVERLAY,-1);
        RenderSubmitUtils.submitPart(collector,poseStack,RenderTypes.entityCutoutCull(texture),top,state.lightCoords,OverlayTexture.NO_OVERLAY,-1);
        poseStack.popPose();
        super.submit(state,poseStack,collector,camera);
    }
    public static class IceSpikeModel {
        public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID,"ice_spike"),"main");
        public static LayerDefinition createBodyLayer(){
            MeshDefinition mesh=new MeshDefinition(); PartDefinition root=mesh.getRoot();
            PartDefinition bottom=root.addOrReplaceChild("bottom",CubeListBuilder.create().texOffs(0,0).addBox(-1,-25,-9,10,24,10),PartPose.offset(-4,25,4));
            bottom.addOrReplaceChild("cube_r1",CubeListBuilder.create().texOffs(40,3).addBox(-5,-10,-1,6,10,6),PartPose.offsetAndRotation(8,0,-8,.3295f,-.1172f,.3295f));
            bottom.addOrReplaceChild("cube_r2",CubeListBuilder.create().texOffs(40,3).addBox(-5,-10,-1,6,10,6),PartPose.offsetAndRotation(0,0,0,-2.812f,.1172f,2.812f));
            PartDefinition middle=root.addOrReplaceChild("middle",CubeListBuilder.create().texOffs(0,34).addBox(-1,-25,-1,8,22,8),PartPose.offset(-3,3,-3));
            middle.addOrReplaceChild("cube_r3",CubeListBuilder.create().texOffs(40,3).addBox(-5,-10,-1,6,8,6),PartPose.offsetAndRotation(6,0,6,-1.3526f,-1.3526f,1.5708f));
            middle.addOrReplaceChild("cube_r4",CubeListBuilder.create().texOffs(40,3).addBox(-5,-10,-1,6,8,6),PartPose.offsetAndRotation(0,0,0,1.789f,1.3526f,1.5708f));
            PartDefinition top=root.addOrReplaceChild("top",CubeListBuilder.create().texOffs(39,38).addBox(-1,-25,-3,4,22,4),PartPose.offset(-1,-19,1));
            top.addOrReplaceChild("cube_r5",CubeListBuilder.create().texOffs(40,3).addBox(-5,-10,-1,6,8,6),PartPose.offsetAndRotation(2,0,-2,.1719f,-.0302f,.1719f));
            top.addOrReplaceChild("cube_r6",CubeListBuilder.create().texOffs(40,3).addBox(-5,-10,-1,6,8,6),PartPose.offsetAndRotation(0,0,0,-2.9697f,.0302f,2.9697f));
            return LayerDefinition.create(mesh,64,64);
        }
    }
}
