package io.redspace.ironsspellbooks.entity.spells.ender_chain;

import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.render.RenderHelper;
import io.redspace.ironsspellbooks.render.SpellRenderingHelper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
public class EnderChainRenderer extends EntityRenderer<EnderChain, EnderChainRenderer.State> {
    public static final Identifier CHAIN_TEXTURE = IronsSpellbooks.id("textures/entity/ender_chain.png");

    public static class State extends EntityRenderState {
        public Vec3 chainEnd = Vec3.ZERO;
        public float warmup;
    }

    public EnderChainRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EnderChain entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        var parts = entity.getParts();
        if (parts == null || parts.length == 0) {
            state.chainEnd = Vec3.ZERO;
        } else {
            var last = parts[parts.length - 1];
            Vec3 lastWorld = new Vec3(
                    Mth.lerp(partialTick, last.xOld, last.getX()),
                    Mth.lerp(partialTick, last.yOld, last.getY()),
                    Mth.lerp(partialTick, last.zOld, last.getZ()));
            state.chainEnd = lastWorld.subtract(state.x, state.y, state.z);
        }
        state.warmup = Mth.clamp((entity.warmup + partialTick) / EnderChain.VISUAL_WARMUP_TIME, 0, 1f);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.chainEnd.lengthSqr() > 1.0E-8) {
            renderChainBetween(Vec3.ZERO, state.chainEnd, poseStack, collector, state.warmup);
        }
        super.submit(state, poseStack, collector, camera);
    }

    public static void renderChainBetween(Vec3 start, Vec3 to, PoseStack poseStack, SubmitNodeCollector collector) {
        renderChainBetween(start, to, poseStack, collector, 1f);
    }

    public static void renderChainBetween(Vec3 start, Vec3 to, PoseStack poseStack, SubmitNodeCollector collector, float warmupPercent) {
        Vec3 delta = to.subtract(start);
        float distance = (float) delta.length();
        if (distance < 1.0E-4f) return;
        Vec3 direction = delta.normalize();
        Quaternionf rotation = new Quaternionf().rotationTo(
                new Vector3f(0, 0, 1),
                new Vector3f((float) direction.x, (float) direction.y, (float) direction.z));
        Vec3 origin = Vec3.ZERO;
        Vec3 destination = new Vec3(0, 0, distance);
        if (warmupPercent < 1) origin = destination.scale(1 - warmupPercent);

                final Vec3 startPoint = origin;
        final Vec3 endPoint = destination;
poseStack.pushPose();
        poseStack.translate(start.x, start.y, start.z);
        poseStack.mulPose(new Matrix4f().rotation(rotation));
        collector.submitCustomGeometry(poseStack, RenderHelper.CustomerRenderType.magicNoCull(CHAIN_TEXTURE), (pose, consumer) -> {
            SpellRenderingHelper.drawQuad(startPoint, endPoint, 1, 0, pose, consumer, 255, 255, 255, 255, 0, distance);
            SpellRenderingHelper.drawQuad(startPoint, endPoint, 0, 1, pose, consumer, 255, 255, 255, 255, 0, distance);
        });
        poseStack.popPose();
    }
}
