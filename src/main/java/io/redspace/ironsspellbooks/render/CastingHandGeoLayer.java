package io.redspace.ironsspellbooks.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.skillcasting.client.render.SkillcastLevelRenderableManager;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class CastingHandGeoLayer<T extends LivingEntity & GeoAnimatable> extends GeoRenderLayer<T> {
    private final String rightArmBone;
    private final String leftArmBone;

    public CastingHandGeoLayer(GeoRenderer<T> renderer) {
        this(renderer, PartNames.RIGHT_ARM, PartNames.LEFT_ARM);
    }

    public CastingHandGeoLayer(GeoRenderer<T> renderer, String rightArmBone, String leftArmBone) {
        super(renderer);
        this.rightArmBone = rightArmBone;
        this.leftArmBone = leftArmBone;
        if (renderer instanceof EntityRenderer<?> entityRenderer) {
            SkillcastLevelRenderableManager.registerHandRecorder(entityRenderer);
        }
    }

    @Override
    public void renderForBone(PoseStack poseStack, T animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        super.renderForBone(poseStack, animatable, bone, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
        HumanoidArm arm = SkillcastLevelRenderableManager.castingHand(animatable);
        if (arm == null) {
            return;
        }
        String armBone = arm == HumanoidArm.RIGHT ? rightArmBone : leftArmBone;
        if (!bone.getName().equals(armBone)) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(bone.getPivotX() / 16f, bone.getPivotY() / 16f, bone.getPivotZ() / 16f);
        // geckolib bakes bones mirrored on x and y relative to vanilla models
        poseStack.mulPose(Axis.ZP.rotationDegrees(180));
        SkillcastLevelRenderableManager.recordHand(animatable, poseStack, packedLight, arm);
        poseStack.popPose();
    }
}
