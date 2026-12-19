package io.redspace.ironsspellbooks.entity.spells.shield;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.render.RenderHelper;
import io.redspace.ironsspellbooks.render.RenderSubmitUtils;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec2;

public class ShieldRenderer extends EntityRenderer<ShieldEntity, ShieldRenderer.State> {
    public static final Identifier SPECTRAL_OVERLAY_TEXTURE = IronsSpellbooks.id("textures/entity/shield/shield_overlay.png");
    private final ShieldModel model;
    private final ShieldTrimModel trimModel;

    public static class State extends EntityRenderState {
        public float width;
        public float yaw;
        public float pitch;
        public float swirlU;
        public float swirlV;
    }

    public ShieldRenderer(Context context) {
        super(context);
        this.model = new ShieldModel(context.bakeLayer(ShieldModel.LAYER_LOCATION));
        this.trimModel = new ShieldTrimModel(context.bakeLayer(ShieldTrimModel.LAYER_LOCATION));
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(ShieldEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.width = entity.getBbWidth() * .65f;
        state.yaw = -entity.getYRot();
        state.pitch = entity.getXRot();
        Vec2 offset = getEnergySwirlOffset(entity, partialTick);
        state.swirlU = offset.x;
        state.swirlV = offset.y;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, state.yaw);
        poseStack.rotateDegrees(Axis.XP, state.pitch);
        poseStack.scale(state.width, state.width, state.width);
        int color = RenderHelper.colorf(.65f, .65f, .65f);
        RenderSubmitUtils.submitPart(collector, poseStack,
                RenderTypes.energySwirl(SPECTRAL_OVERLAY_TEXTURE, state.swirlU, state.swirlV),
                model.bb_main, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
        RenderSubmitUtils.submitPart(collector, poseStack,
                RenderTypes.energySwirl(ShieldTrimLayer.TEXTURE, 0, 0),
                trimModel.bb_main, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static float shittyNoise(float f) {
        return (float)(Math.sin(f / 4) + 2 * Math.sin(f / 3) + 3 * Math.sin(f / 2) + 4 * Math.sin(f)) * .25f;
    }

    public static Vec2 getEnergySwirlOffset(ShieldEntity entity, float partialTicks, int offset) {
        float f = (entity.tickCount + partialTicks) * .02f;
        return new Vec2(shittyNoise(1.2f * f + offset), shittyNoise(f + 456 + offset));
    }

    public static Vec2 getEnergySwirlOffset(ShieldEntity entity, float partialTicks) {
        return getEnergySwirlOffset(entity, partialTicks, 0);
    }
}
