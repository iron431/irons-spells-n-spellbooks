package io.redspace.ironsspellbooks.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.item.armor.IArmorCapeProvider;
import io.redspace.ironsspellbooks.registries.DataAttachmentRegistry;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.function.Consumer;
public class ArmorCapeLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public static final ModelLayerLocation ARMOR_CAPE_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "armor_cape"), "main");
    private final ModelPart cape;
    private final Consumer<PoseStack> bodyTransformer;

    public ArmorCapeLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
        this.cape = Minecraft.getInstance().getEntityModels().bakeLayer(ARMOR_CAPE_LAYER).getChild("cape");
        this.bodyTransformer = poseStack -> this.getParentModel().body.translateAndRotate(poseStack);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("cape",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -1.0F, 10.0F, 16.0F, 1.0F,
                        CubeDeformation.NONE, 1.0F, 0.5F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight,
                       AvatarRenderState state, float yRot, float xRot) {
        if (!(Minecraft.getInstance().level.getEntity(state.id) instanceof AbstractClientPlayer player) || !shouldRender(player, state)) {
            return;
        }
        Identifier texture = ((IArmorCapeProvider) player.getItemBySlot(EquipmentSlot.CHEST).getItem()).getCapeIdentifier();
        var capeData = player.getData(DataAttachmentRegistry.CAPE_DATA);
        if (capeData.lastTick != player.tickCount) {
            capeData.moveCloak(player);
            capeData.lastTick = player.tickCount;
        }

        float partialTick = state.partialTick;
        double d0 = Mth.lerp(partialTick, capeData.xCloakO, capeData.xCloak) - Mth.lerp(partialTick, player.xOld, player.getX());
        double d1 = Mth.lerp(partialTick, capeData.yCloakO, capeData.yCloak) - Mth.lerp(partialTick, player.yOld, player.getY());
        double d2 = Mth.lerp(partialTick, capeData.zCloakO, capeData.zCloak) - Mth.lerp(partialTick, player.zOld, player.getZ());
        float bodyRot = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        double sin = Mth.sin(bodyRot * (float)(Math.PI / 180.0));
        double cos = -Mth.cos(bodyRot * (float)(Math.PI / 180.0));
        float flap = Mth.clamp((float)d1 * 10.0F, -6.0F, 32.0F);
        float lean = Mth.clamp((float)(d0 * sin + d2 * cos) * 100.0F, 0.0F, 150.0F);
        float lean2 = Mth.clamp((float)(d0 * cos - d2 * sin) * 100.0F, -20.0F, 20.0F);
        flap += Mth.sin(state.walkAnimationPos * 6.0F) * 32.0F * state.walkAnimationSpeed;

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);
        if (state.pose == net.minecraft.world.entity.Pose.CROUCHING) {
            flap += 25.0F;
            cape.z = 1.4F;
            cape.y = 1.85F;
        } else {
            cape.z = 0.0F;
            cape.y = 0.0F;
        }
        bodyTransformer.accept(poseStack);
        poseStack.rotateDegrees(Axis.XP, 6.0F + lean / 2.0F + flap);
        poseStack.rotateDegrees(Axis.ZP, lean2 / 2.0F);
        poseStack.rotateDegrees(Axis.YP, 180.0F - lean2 / 2.0F);
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(texture), cape,
                packedLight, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
    }

    private static boolean shouldRender(AbstractClientPlayer player, AvatarRenderState state) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return !chest.is(Items.ELYTRA)
                && chest.getItem() instanceof IArmorCapeProvider
                && state.skin.cape() == null
                && !player.hasEffect(MobEffectRegistry.ANGEL_WINGS);
    }
}
