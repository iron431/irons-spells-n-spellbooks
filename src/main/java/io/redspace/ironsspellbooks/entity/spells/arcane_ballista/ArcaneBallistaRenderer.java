package io.redspace.ironsspellbooks.entity.spells.arcane_ballista;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Quaternionf;

@OnlyIn(Dist.CLIENT)
public class ArcaneBallistaRenderer extends EntityRenderer<ArcaneBallistaEntity> {
    private static final ResourceLocation END_CRYSTAL_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_crystal/end_crystal.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(END_CRYSTAL_LOCATION);
    private static final float SIN_45 = (float) Math.sin(Math.PI / 4);

    private final ModelPart cube;
    private final ModelPart glass;
    private final ModelPart base;

    public ArcaneBallistaRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
        ModelPart modelpart = context.bakeLayer(ModelLayers.END_CRYSTAL);
        this.glass = modelpart.getChild("glass");
        this.cube = modelpart.getChild("cube");
        this.base = modelpart.getChild("base");
    }

    @Override
    public void render(ArcaneBallistaEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float bob = getY(entity, partialTicks);
        float spin = ((float) entity.tickCount + partialTicks) * 3.0F;
        float chargePulse = entity.isCharging() ? 1f + entity.getChargeProgress() * 0.35f : 1f;
        VertexConsumer vertexconsumer = buffer.getBuffer(RENDER_TYPE);

        poseStack.pushPose();
        poseStack.scale(2.0F * chargePulse, 2.0F * chargePulse, 2.0F * chargePulse);
        poseStack.translate(0.0F, -0.5F, 0.0F);
        int overlay = OverlayTexture.NO_OVERLAY;

        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.translate(0.0F, 1.5F + bob / 2.0F, 0.0F);
        poseStack.mulPose(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SIN_45, 0.0F, SIN_45));
        this.glass.render(poseStack, vertexconsumer, packedLight, overlay);
        poseStack.scale(0.875F, 0.875F, 0.875F);
        poseStack.mulPose(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SIN_45, 0.0F, SIN_45));
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        this.glass.render(poseStack, vertexconsumer, packedLight, overlay);
        poseStack.scale(0.875F, 0.875F, 0.875F);
        poseStack.mulPose(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SIN_45, 0.0F, SIN_45));
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        this.cube.render(poseStack, vertexconsumer, packedLight, overlay);
        poseStack.popPose();
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static float getY(ArcaneBallistaEntity entity, float partialTick) {
        return -1;
//        float f = (float) entity.time + partialTick;
//        float f1 = Mth.sin(f * 0.2F) / 2.0F + 0.5F;
//        f1 = (f1 * f1 + f1) * 0.4F;
//        return f1 - 1.4F;
    }

    @Override
    public ResourceLocation getTextureLocation(ArcaneBallistaEntity entity) {
        return END_CRYSTAL_LOCATION;
    }

}
