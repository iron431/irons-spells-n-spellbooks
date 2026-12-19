package io.redspace.ironsspellbooks.entity.spells.thrown_spear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.entity.spells.lightning_lance.LightningLanceRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

public class ThrownSpearRenderer extends EntityRenderer<ThrownSpear, ThrownSpearRenderer.State> {
    public static class State extends EntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public float yaw;
        public float pitch;
        public boolean channeled;
    }

    public ThrownSpearRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(ThrownSpear entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        var item = entity.getWeaponItem();
        if (item.isEmpty()) {
            state.item.clear();
        } else {
            Minecraft.getInstance().getItemModelResolver().updateForNonLiving(state.item, item, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity);
        }
        state.yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        state.pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        state.channeled = entity.isChanneled();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item.isEmpty()) return;
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.XP, 90);
        poseStack.rotateDegrees(Axis.ZP, -state.yaw);
        poseStack.rotateDegrees(Axis.XP, -state.pitch + 10);
        poseStack.translate(0, -1.5, 0);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        if (state.channeled) {
            poseStack.rotateDegrees(Axis.XP, 80);
            LightningLanceRenderer.renderModel(poseStack, collector, state.ageInTicks);
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
