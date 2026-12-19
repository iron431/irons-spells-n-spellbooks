package io.redspace.ironsspellbooks.render;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Pose;

public class AngelWingsModel {
    public static final String MAIN = "main";
    public static final String ANGEL_WINGS = "angel_wings";
    public static final ModelLayerLocation ANGEL_WINGS_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, ANGEL_WINGS), MAIN);

    public final ModelPart rightWing;
    public final ModelPart leftWing;

    public AngelWingsModel(ModelPart root) {
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation deformation = new CubeDeformation(1.0F);
        root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(22, 0)
                .addBox(-10.0F, 0.0F, 0.0F, 10.0F, 20.0F, 2.0F, deformation),
                PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.2617994F, 0.0F, -0.2617994F));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(22, 0).mirror()
                .addBox(0.0F, 0.0F, 0.0F, 10.0F, 20.0F, 2.0F, deformation),
                PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.2617994F, 0.0F, 0.2617994F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public void setupAnim(AvatarRenderState state) {
        float pitch = 0.2617994F;
        float roll = -0.2617994F;
        float yaw = 0.0F;
        float yOffset = 0.0F;
        if (state.fallFlyingTimeInTicks > 0) {
            float glide = state.fallFlyingScale();
            pitch = glide * 0.34906584F + (1.0F - glide) * pitch;
            roll = glide * (-(float)Math.PI / 2F) + (1.0F - glide) * roll;
        } else if (state.pose == Pose.CROUCHING) {
            pitch = 0.6981317F;
            roll = -(float)Math.PI / 4F;
            yOffset = 3.0F;
            yaw = 0.08726646F;
        }
        leftWing.y = yOffset;
        leftWing.xRot = pitch;
        leftWing.zRot = roll;
        leftWing.yRot = yaw;
        rightWing.yRot = -leftWing.yRot;
        rightWing.y = leftWing.y;
        rightWing.xRot = leftWing.xRot;
        rightWing.zRot = -leftWing.zRot;
    }
}
