package io.redspace.skillcasting.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(Dist.CLIENT)
public class CastingHandLayer<T extends LivingEntity, M extends EntityModel<T> & ArmedModel> extends RenderLayer<T, M> {
    public CastingHandLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
        if (renderer instanceof EntityRenderer<?> entityRenderer) {
            SkillcastLevelRenderableManager.registerHandRecorder(entityRenderer);
        }
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        recordCastingHand(getParentModel(), entity, poseStack, packedLight);
    }

    private static void recordCastingHand(ArmedModel model, LivingEntity entity, PoseStack poseStack, int packedLight) {
        HumanoidArm arm = SkillcastLevelRenderableManager.castingHand(entity);
        if (arm == null) {
            return;
        }
        if (model instanceof HumanoidModel<?> humanoidModel && !armPart(humanoidModel, arm).visible) {
            return;
        }
        poseStack.pushPose();
        model.translateToHand(arm, poseStack);
        SkillcastLevelRenderableManager.recordHand(entity, poseStack, packedLight, arm);
        poseStack.popPose();
    }

    private static ModelPart armPart(HumanoidModel<?> model, HumanoidArm arm) {
        if (arm == HumanoidArm.LEFT) {
            return model.leftArm;
        }
        return model.rightArm;
    }

    // PlayerAnimator's first-person pass keeps only PlayerItemInHandLayer layers on the local player.
    private static class PlayerCastingHandLayer<T extends Player, M extends EntityModel<T> & ArmedModel & HeadedModel> extends PlayerItemInHandLayer<T, M> {
        PlayerCastingHandLayer(RenderLayerParent<T, M> renderer, ItemInHandRenderer itemInHandRenderer) {
            super(renderer, itemInHandRenderer);
            if (renderer instanceof EntityRenderer<?> entityRenderer) {
                SkillcastLevelRenderableManager.registerHandRecorder(entityRenderer);
            }
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            recordCastingHand(getParentModel(), entity, poseStack, packedLight);
        }
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new PlayerCastingHandLayer<>(playerRenderer, event.getContext().getItemInHandRenderer()));
            }
        }
        for (EntityType<?> type : event.getEntityTypes()) {
            addTo(event.getRenderer(type));
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addTo(@Nullable EntityRenderer<?> renderer) {
        if (renderer instanceof LivingEntityRenderer livingRenderer && livingRenderer.getModel() instanceof ArmedModel) {
            livingRenderer.addLayer(new CastingHandLayer(livingRenderer));
        }
    }
}
