package io.redspace.skillcasting.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.skillcasting.data.cast.ActiveCast;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.cast.EntityCasterRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

import java.util.function.Consumer;

public final class LevelRenderable {
    @FunctionalInterface
    public interface Renderer {
        void render(PoseStack poseStack, MultiBufferSource buf, int packedLight, float partialTick, ActiveCast activeCast);
    }

    @FunctionalInterface
    public interface HandTransform {
        void apply(PoseStack poseStack, HumanoidArm arm);
    }

    public enum Anchor {
        HAND,
        WORLD
    }

    private final Anchor anchor;
    private final Renderer renderer;
    private HandTransform handTransform = (poseStack, arm) -> {
    };
    private Consumer<PoseStack> worldTransform = poseStack -> {
    };
    private boolean rotateWithCast;
    private boolean hiddenInFirstPerson;
    private boolean growIn;

    private LevelRenderable(Anchor anchor, Renderer renderer) {
        this.anchor = anchor;
        this.renderer = renderer;
    }

    public static LevelRenderable atHand(Renderer renderer) {
        return new LevelRenderable(Anchor.HAND, renderer);
    }

    public static LevelRenderable inWorld(Renderer renderer) {
        return new LevelRenderable(Anchor.WORLD, renderer);
    }

    public LevelRenderable handTransform(HandTransform handTransform) {
        this.handTransform = handTransform;
        return this;
    }

    /**
     * Applied after the pose stack is placed at the cast position, and rotated if {@link #rotateWithCast}.
     */
    public LevelRenderable worldTransform(Consumer<PoseStack> worldTransform) {
        this.worldTransform = worldTransform;
        return this;
    }

    public LevelRenderable rotateWithCast() {
        this.rotateWithCast = true;
        return this;
    }

    public LevelRenderable hiddenInFirstPerson() {
        this.hiddenInFirstPerson = true;
        return this;
    }

    /**
     * Grows the model to full size as the cast charges.
     */
    public LevelRenderable growIn() {
        this.growIn = true;
        return this;
    }

    public Anchor anchor() {
        return anchor;
    }

    public boolean rotatesWithCast() {
        return rotateWithCast;
    }

    public void renderAtHand(PoseStack poseStack, MultiBufferSource buf, int packedLight, float partialTick, ActiveCast activeCast, HumanoidArm arm) {
        if (hiddenInFirstPerson && isLocalFirstPerson(activeCast.context().caster())) {
            return;
        }
        handTransform.apply(poseStack, arm);
        render(poseStack, buf, packedLight, partialTick, activeCast);
    }

    public void renderInWorld(PoseStack poseStack, MultiBufferSource buf, int packedLight, float partialTick, ActiveCast activeCast) {
        worldTransform.accept(poseStack);
        render(poseStack, buf, packedLight, partialTick, activeCast);
    }

    private void render(PoseStack poseStack, MultiBufferSource buf, int packedLight, float partialTick, ActiveCast activeCast) {
        if (growIn) {
            long gameTime = activeCast.context().caster().level().getGameTime();
            float scale = (float) Mth.smoothstep(Mth.clamp(activeCast.completionPercent(gameTime, partialTick) + .3f, 0, 1));
            poseStack.scale(scale, scale, scale);
        }
        renderer.render(poseStack, buf, packedLight, partialTick, activeCast);
    }

    private static boolean isLocalFirstPerson(CasterRef casterRef) {
        Minecraft minecraft = Minecraft.getInstance();
        return casterRef instanceof EntityCasterRef entityCasterRef && entityCasterRef.entity() == minecraft.player && minecraft.options.getCameraType().isFirstPerson();
    }
}
