package io.redspace.ironsspellbooks.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
public class AngelWingsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier WINGS_LOCATION = IronsSpellbooks.id("textures/entity/angel_wings.png");
    private final AngelWingsModel wings;

    public AngelWingsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
        this.wings = new AngelWingsModel(Minecraft.getInstance().getEntityModels().bakeLayer(AngelWingsModel.ANGEL_WINGS_LAYER));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight,
                       AvatarRenderState state, float yRot, float xRot) {
        if (!(Minecraft.getInstance().level.getEntity(state.id) instanceof AbstractClientPlayer player) || !shouldRender(player)) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.0D, 0.125D);
        this.getParentModel().body.translateAndRotate(poseStack);
        this.wings.setupAnim(state);
        var renderType = RenderTypes.energySwirl(WINGS_LOCATION, 0, 0);
        RenderSubmitUtils.submitPart(collector, poseStack, renderType, wings.leftWing, packedLight, OverlayTexture.NO_OVERLAY, -1);
        RenderSubmitUtils.submitPart(collector, poseStack, renderType, wings.rightWing, packedLight, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
    }

    private static boolean shouldRender(AbstractClientPlayer player) {
        return !player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
                && player.hasEffect(MobEffectRegistry.ANGEL_WINGS);
    }
}
