package io.redspace.ironsspellbooks.entity.spells.ender_chain;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
public class ArcaneShackleRenderer extends EntityRenderer<ArcaneShackleProjectile, ArcaneShackleRenderer.State> {
    public static class State extends EntityRenderState {
    }

    public ArcaneShackleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        for (int i = 0; i < 3; i++) {
            poseStack.rotateDegrees(com.mojang.math.Axis.YP, state.ageInTicks * 8);
            poseStack.pushPose();
            float scale = (1 + i * .4f) * 0.5f;
            poseStack.scale(scale, scale, scale);
            poseStack.rotateDegrees(com.mojang.math.Axis.ZP, 40 * (i - 1));
            renderChainRing(poseStack, collector, 0.5f);
            poseStack.popPose();
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    public static void renderChainRing(PoseStack poseStack, SubmitNodeCollector collector, float radius) {
        Vec3[] corners = new Vec3[]{new Vec3(1, 0, 1), new Vec3(-1, 0, 1), new Vec3(-1, 0, -1), new Vec3(1, 0, -1)};
        for (int i = 0; i < 4; i++) {
            EnderChainRenderer.renderChainBetween(corners[i].scale(radius), corners[(i + 1) % 4].scale(radius), poseStack, collector);
        }
    }
}
