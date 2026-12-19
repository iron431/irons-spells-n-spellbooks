package io.redspace.ironsspellbooks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.render.RenderHelper;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer.class)
public abstract class SpinAttackEffectLayerMixin {
    @Redirect(
            method = "submit",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;III)V"
            )
    )
    private <S> void irons_spellbooks$renderSpellShieldSpinEffect(
            OrderedSubmitNodeCollector collector,
            Model<? super S> model,
            S renderState,
            PoseStack poseStack,
            Identifier texture,
            int lightCoords,
            int overlayCoords,
            int outlineColor
    ) {
        if (renderState instanceof EntityRenderState state
                && Minecraft.getInstance().level != null
                && false /* Spell Shield effect is not registered in the 26.3 branch */) {
            RenderType renderType = RenderHelper.CustomerRenderType.magic(texture);
            collector.submitModel(model, renderState, poseStack, renderType,
                    LightCoordsUtil.FULL_BRIGHT, overlayCoords, outlineColor);
        } else {
            collector.submitModel(model, renderState, poseStack, texture, lightCoords, overlayCoords, outlineColor);
        }
    }
}
