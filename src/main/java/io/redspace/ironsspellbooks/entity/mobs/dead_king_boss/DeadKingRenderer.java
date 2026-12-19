package io.redspace.ironsspellbooks.entity.mobs.dead_king_boss;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class DeadKingRenderer extends AbstractSpellCastingMobRenderer {
    static final DataTicket<AbstractSpellCastingMob> ENTITY =
            DataTicket.create("irons_spellbooks:dead_king_entity", AbstractSpellCastingMob.class);

    public DeadKingRenderer(EntityRendererProvider.Context context) {
        super(context, new DeadKingModel(), false);
        this.shadowRadius = 0.65f;
        getRenderLayers().add(new DeadKingEmissiveLayer(this));
    }

    @Override
    public void addRenderData(AbstractSpellCastingMob animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
        super.addRenderData(animatable, instance, state, partialTick);
        state.addGeckolibData(ENTITY, animatable);
    }

    @Override
    public void preRenderPass(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {
        if (info.getGeckolibData(ENTITY) instanceof DeadKingBoss boss) {
            info.poseStack().scale(1.3f, 1.3f, 1.3f);
            // Restore the procedural humanoid pose that the 1.21.1 model applied
            // after GeckoLib's keyframes. In 26.3 this must be added to the
            // render-state bone snapshots instead of mutating shared model bones.
            info.addBoneUpdater((pass, bones) -> applyOriginalHumanoidPose(boss, pass, bones));
        }
        super.preRenderPass(info, collector);
    }

    private static void applyOriginalHumanoidPose(DeadKingBoss boss,
                                                   RenderPassInfo<HumanoidGeoRenderState> pass,
                                                   BoneSnapshots bones) {
        float partialTick = pass.renderState().getPartialTick();
        float animationTime = boss.tickCount + partialTick;
        boolean finalPhase = boss.isPhase(DeadKingBoss.Phases.FinalPhase);
        // GeckoLib 5.5.7 can extrapolate the first scale keyframe backwards on this
        // one-shot clip, producing values above 1 (the legs were observed at 7.22x).
        // Keep detached legs at their normal size, while preserving the authored fade to zero.
        if (boss.isPhaseTransitioning()) {
            clampLegScale(bones, "left_leg");
            clampLegScale(bones, "right_leg");
        }


        // The original 1.21.1 renderer permanently hid both leg bones in phase two.
        // The death clip still detaches and fades them during the transition; once the
        // boss enters its final form they must stay hidden rather than remain as loose
        // full-size geometry around the arena.
        bones.get("left_leg").ifPresent(snapshot -> snapshot.skipRender(finalPhase));
        bones.get("right_leg").ifPresent(snapshot -> snapshot.skipRender(finalPhase));

        // Restore DeadKingModel#setCustomAnimations from 1.21.1.
        // The final phase leans the torso back while keeping the head attached to the body.
        if (boss.isPhase(DeadKingBoss.Phases.FinalPhase) && !boss.isTransitionAnimationActive()) {
            float torsoHeight = 18.0F;
            float range = 20.0F;
            float torsoRotation = (Mth.sin(animationTime * .05F) * range - range - 30.0F)
                    * Mth.DEG_TO_RAD / 2.0F;
            addRotation(bones, "torso", torsoRotation, 0, 0);
            addPosition(bones, "torso", 0,
                    torsoHeight * (Mth.cos(Mth.PI - torsoRotation) + 1.0F),
                    1.0F - torsoHeight * Mth.sin(Mth.PI - torsoRotation));
        }

        // Head tracking is an idle pose, not another animation layer. Applying it while
        // a spell/attack clip owns the head causes the two rotations to fight each other.
        if (!boss.isPhaseTransitioning() && !boss.isAnimating()) {
            float pitch = Mth.lerp(partialTick, -boss.xRotO, -boss.getXRot()) * Mth.DEG_TO_RAD;
            float yaw = Mth.lerp(partialTick,
                    Mth.wrapDegrees(-boss.yHeadRotO + boss.yBodyRotO) * Mth.DEG_TO_RAD,
                    Mth.wrapDegrees(-boss.yHeadRot + boss.yBodyRot) * Mth.DEG_TO_RAD);
            addRotation(bones, "head", pitch, yaw, 0);
        }

        float limbSwingAmount = 0;
        float limbSwingSpeed = 0;
        if (boss.isAlive()) {
            limbSwingAmount = boss.walkAnimation.speed(partialTick);
            limbSwingSpeed = boss.walkAnimation.position(partialTick);
            if (boss.isBaby()) {
                limbSwingSpeed *= 3.0F;
            }
            limbSwingAmount = Math.min(limbSwingAmount, 1.0F);
        }

        // Same passenger pose and directional leg stride as the original model.
        if (boss.isPassenger() && boss.getVehicle() != null && boss.getVehicle().shouldRiderSit()) {
            addRotation(bones, "right_leg", 1.4137167F, -(float) Math.PI / 10F, -0.07853982F);
            addRotation(bones, "left_leg", 1.4137167F, (float) Math.PI / 10F, 0.07853982F);
        } else if (!boss.isPhaseTransitioning() && (!boss.isAnimating() || boss.shouldAlwaysAnimateLegs())) {
            float strength = .75f;
            var facing = boss.getForward().multiply(1, 0, 1).normalize();
            var momentum = boss.getDeltaMovement().multiply(1, 0, 1).normalize();
            var facingOrth = new net.minecraft.world.phys.Vec3(-facing.z, 0, facing.x);
            float directionForward = (float) facing.dot(momentum);
            float directionSide = (float) facingOrth.dot(momentum) * .35f;
            float rightLateral = -Mth.sin(limbSwingSpeed * 0.6662F) * 4 * limbSwingAmount;
            float leftLateral = -Mth.sin(limbSwingSpeed * 0.6662F - Mth.PI) * 4 * limbSwingAmount;

            addPosition(bones, "right_leg", rightLateral * directionSide,
                    Mth.cos(limbSwingSpeed * 0.6662F) * 4 * strength * limbSwingAmount,
                    rightLateral * directionForward);
            addRotation(bones, "right_leg",
                    Mth.cos(limbSwingSpeed * 0.6662F) * 1.4F * limbSwingAmount * strength, 0, 0);
            addPosition(bones, "left_leg", leftLateral * directionSide,
                    Mth.cos(limbSwingSpeed * 0.6662F - Mth.PI) * 4 * strength * limbSwingAmount,
                    leftLateral * directionForward);
            addRotation(bones, "left_leg",
                    Mth.cos(limbSwingSpeed * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount * strength, 0, 0);

            if (boss.bobBodyWhileWalking()) {
                addPosition(bones, "body", 0,
                        Mth.abs(Mth.cos((limbSwingSpeed * 1.2662F - Mth.PI * .5f) * .5f))
                                * 2 * strength * limbSwingAmount,
                        0);
            }
        }

        if (!boss.isAnimating()) {
            addRotation(bones, "right_arm",
                    Mth.cos(limbSwingSpeed * 0.6662F + Mth.PI) * 2.0F * limbSwingAmount * 0.5F, 0, 0);
            addRotation(bones, "left_arm",
                    Mth.cos(limbSwingSpeed * 0.6662F) * 2.0F * limbSwingAmount * 0.5F, 0, 0);
            addRotation(bones, "right_arm",
                    Mth.sin(animationTime * 0.067F) * 0.05F, 0,
                    Mth.cos(animationTime * 0.09F) * 0.05F + 0.05F);
            addRotation(bones, "left_arm",
                    -Mth.sin(animationTime * 0.067F) * 0.05F, 0,
                    -(Mth.cos(animationTime * 0.09F) * 0.05F + 0.05F));

            if (boss.isDrinkingPotion()) {
                boolean leftHanded = boss.isLeftHanded();
                addRotation(bones, leftHanded ? "left_arm" : "right_arm",
                        35 * Mth.DEG_TO_RAD,
                        (leftHanded ? -25 : 25) * Mth.DEG_TO_RAD,
                        (leftHanded ? 15 : -15) * Mth.DEG_TO_RAD);
            }
        }

        // Restore the original independent jaw and hair motion. These are absolute
        // X rotations in the original model, so they must replace only that axis.
        setRotationX(bones, "jaw", Mth.sin(animationTime * .05F) * 5.0F * Mth.DEG_TO_RAD);
        setRotationX(bones, "hair", (Mth.sin(animationTime * .1F) * 10.0F - 30.0F) * Mth.DEG_TO_RAD);
        setRotationX(bones, "hair2", Mth.sin(animationTime * .15F) * 15.0F * Mth.DEG_TO_RAD);
    }

    private static void clampLegScale(BoneSnapshots bones, String boneName) {
        bones.get(boneName).ifPresent(snapshot -> snapshot.setScale(
                Mth.clamp(snapshot.getScaleX(), 0.0F, 1.0F),
                Mth.clamp(snapshot.getScaleY(), 0.0F, 1.0F),
                Mth.clamp(snapshot.getScaleZ(), 0.0F, 1.0F)));
    }
    private static void addRotation(BoneSnapshots bones, String boneName, float x, float y, float z) {
        bones.get(boneName).ifPresent(snapshot -> snapshot.setRotation(
                wrapRadians(snapshot.getRotX() + x),
                wrapRadians(snapshot.getRotY() + y),
                wrapRadians(snapshot.getRotZ() + z)));
    }

    // Same radian wrapping used by the original TransformStack in 1.21.1.
    private static float wrapRadians(float value) {
        float twoPi = 6.2831f;
        float pi = 3.14155f;
        float wrapped = value % twoPi;
        if (wrapped >= pi) wrapped -= twoPi;
        if (wrapped < -pi) wrapped += twoPi;
        return wrapped;
    }

    private static void addPosition(BoneSnapshots bones, String boneName, float x, float y, float z) {
        bones.get(boneName).ifPresent(snapshot -> snapshot.setTranslation(
                snapshot.getTranslateX() + x, snapshot.getTranslateY() + y, snapshot.getTranslateZ() + z));
    }

    private static void setRotationX(BoneSnapshots bones, String boneName, float x) {
        bones.get(boneName).ifPresent(snapshot -> snapshot.setRotX(wrapRadians(x)));
    }

    @Override
    public RenderType getRenderType(HumanoidGeoRenderState state, Identifier texture) {
        return state.isInvisible ? RenderTypes.entityTranslucent(texture) : RenderTypes.entityCutout(texture);
    }
}
