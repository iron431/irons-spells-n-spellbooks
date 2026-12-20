package io.redspace.skillcasting.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.skillcasting.Skillcasting;
import io.redspace.skillcasting.client.compat.IrisHelper;
import io.redspace.skillcasting.data.CastContext;
import io.redspace.skillcasting.data.SkillcastingData;
import io.redspace.skillcasting.data.cast.ActiveCast;
import io.redspace.skillcasting.data.cast.CasterId;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.data.cast.EntityCasterRef;
import io.redspace.skillcasting.data.cast.PositionAnchor;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

@EventBusSubscriber(Dist.CLIENT)
public class SkillcastLevelRenderableManager {
    private static final Map<CasterId, Tracked> TRACKED = new HashMap<>();
    private static final Map<Integer, HandRecord> HAND_RECORDS = new HashMap<>();
    private static final Set<EntityRenderer<?>> HAND_RECORDERS = Collections.newSetFromMap(new WeakHashMap<>());

    private record Tracked(CastContext castContext, LevelRenderable renderable, boolean atHand, RenderInfoMutable renderInfo) {
    }

    private record HandRecord(Matrix4f cameraPose, Matrix3f cameraNormal, int packedLight, HumanoidArm arm) {
    }

    private static class RenderInfoMutable {
        Vec3 oldPos = null;
        Vec3 keyPos = null;
        Vec3 oldDir = null;
        Vec3 keyDir = null;
        long lastSampleGameTime = -1;

        void handleUpdate(long gameTime, Vec3 pos, Vec3 dir) {
            if (keyPos == null) {
                oldPos = pos;
                keyPos = pos;
                oldDir = dir;
                keyDir = dir;
            } else if (gameTime != lastSampleGameTime) {
                oldPos = keyPos;
                keyPos = pos;
                oldDir = keyDir;
                keyDir = dir;
            }
            lastSampleGameTime = gameTime;
        }
    }

    public static void clear() {
        TRACKED.clear();
        HAND_RECORDS.clear();
    }

    /**
     * Marks renderer as a model with a hand so that hand-based effects try to render there
     */
    public static void registerHandRecorder(EntityRenderer<?> renderer) {
        HAND_RECORDERS.add(renderer);
    }

    public static void track(CastContext castContext, LevelRenderable renderable) {
        boolean atHand = renderable.anchor() == LevelRenderable.Anchor.HAND && recordsHands(castContext.caster());
        TRACKED.put(castContext.caster().id(), new Tracked(castContext, renderable, atHand, new RenderInfoMutable()));
    }

    private static boolean recordsHands(CasterRef caster) {
        if (caster instanceof EntityCasterRef entityCasterRef) {
            return HAND_RECORDERS.contains(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entityCasterRef.entity()));
        }
        return false;
    }

    /**
     * The arm to pass to {@link #recordHand}, or null when the entity has no hand renderable to draw.
     */
    public static @Nullable HumanoidArm castingHand(LivingEntity entity) {
        Tracked tracked = TRACKED.get(CasterId.entity(entity));
        if (tracked == null || !tracked.atHand) {
            return null;
        }
        ActiveCast activeCast = activeCastOf(tracked);
        if (activeCast == null) {
            return null;
        }
        return SkillcastingUtils.castingArm(entity, activeCast.context().getCastSource());
    }

    /**
     * Call each frame from a layer of a registered renderer, with the pose stack in the frame
     * {@link net.minecraft.client.model.ArmedModel#translateToHand} leaves for {@code arm}.
     */
    public static void recordHand(LivingEntity entity, PoseStack poseStack, int packedLight, HumanoidArm arm) {
        // the shadow map is drawn from the sun's point of view, so its poses do not map back to the camera
        if (IrisHelper.isRenderingShadowPass()) {
            return;
        }
        Matrix4f view = RenderSystem.getModelViewMatrix();
        Matrix4f cameraPose = new Matrix4f(view).mul(poseStack.last().pose());
        Matrix3f cameraNormal = new Matrix3f(view).mul(poseStack.last().normal());
        HAND_RECORDS.put(entity.getId(), new HandRecord(cameraPose, cameraNormal, packedLight, arm));
    }

    @SubscribeEvent
    public static void levelRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        if (TRACKED.isEmpty()) {
            HAND_RECORDS.clear();
            return;
        }
        MultiBufferSource buf = Minecraft.getInstance().renderBuffers().bufferSource();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Iterator<Tracked> iterator = TRACKED.values().iterator();
        while (iterator.hasNext()) {
            Tracked tracked = iterator.next();
            ActiveCast activeCast = activeCastOf(tracked);
            if (activeCast == null) {
                iterator.remove();
                continue;
            }
            CasterRef casterRef = activeCast.context().caster();
            if (tracked.atHand) {
                if (!(casterRef.id() instanceof CasterId.Entity entityId)) {
                    continue;
                }
                HandRecord hand = HAND_RECORDS.get(entityId.entityId());
                if (hand == null) {
                    continue;
                }
                if (!safeRender(tracked, () -> tracked.renderable.renderAtHand(handPose(hand), buf, hand.packedLight(), partialTick, activeCast, hand.arm()))) {
                    iterator.remove();
                }
                continue;
            }
            PoseStack poseStack = new PoseStack();
            Vec3 castingPosition = activeCast.context().position(PositionAnchor.CASTING_POSITION_CENTER);
            Vec3 castingDirection = activeCast.context().direction();
            tracked.renderInfo.handleUpdate(activeCast.context().level().getGameTime(), castingPosition, castingDirection);
            Vec3 renderPos = tracked.renderInfo.oldPos.lerp(castingPosition, partialTick).subtract(event.getCamera().getPosition());
            Vec3 renderDir = tracked.renderInfo.oldDir.lerp(castingDirection, partialTick);
            poseStack.translate(renderPos.x, renderPos.y, renderPos.z);
            if (tracked.renderable.rotatesWithCast()) {
                float pitch = (float) Math.asin(renderDir.y);
                float yaw = (float) Math.atan2(renderDir.x, renderDir.z);
                poseStack.mulPose(Axis.YP.rotationDegrees(yaw * Mth.RAD_TO_DEG));
                poseStack.mulPose(Axis.XP.rotationDegrees(-pitch * Mth.RAD_TO_DEG));
            }
            int packedLight = LevelRenderer.getLightColor(casterRef.level(), BlockPos.containing(activeCast.context().position()));
            if (!safeRender(tracked, () -> tracked.renderable.renderInWorld(poseStack, buf, packedLight, partialTick, activeCast))) {
                iterator.remove();
            }
        }
        HAND_RECORDS.clear();
    }

    private static PoseStack handPose(HandRecord hand) {
        Matrix4f viewInverse = new Matrix4f(RenderSystem.getModelViewMatrix()).invert();
        PoseStack poseStack = new PoseStack();
        poseStack.last().pose().set(viewInverse).mul(hand.cameraPose());
        poseStack.last().normal().set(new Matrix3f(viewInverse).mul(hand.cameraNormal()));
        return poseStack;
    }

    private static @Nullable ActiveCast activeCastOf(Tracked tracked) {
        CasterRef casterRef = tracked.castContext.caster();
        if (!casterRef.isValid()) {
            return null;
        }
        SkillcastingData data = casterRef.skillcastingData();
        ActiveCast activeCast = data.getActiveCast();
        if (activeCast == null || activeCast.context() != tracked.castContext) {
            return null;
        }
        return activeCast;
    }

    private static boolean safeRender(Tracked tracked, Runnable render) {
        try {
            render.run();
            return true;
        } catch (Exception e) {
            Skillcasting.LOGGER.error("Failed to render renderable for skillcast {}", tracked.castContext, e);
            return false;
        }
    }
}
