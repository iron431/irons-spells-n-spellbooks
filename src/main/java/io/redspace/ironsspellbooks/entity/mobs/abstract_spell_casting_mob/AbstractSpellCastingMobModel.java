package io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.WalkAnimationState;
import org.joml.Vector2f;
import software.bernie.geckolib.animatable.GeoReplacedEntity;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public abstract class AbstractSpellCastingMobModel extends DefaultedEntityGeoModel<AbstractSpellCastingMob> {
    private static final float WALK_RATE = 0.6662F;
    private static final float STANCE_FRACTION = 0.6F;
    private static final float STRIDE_PITCH = 1.05F;
    private static final float STRIDE_SLIDE = 4;
    private static final float SIDE_ROLL = 0.3F;
    private static final float SIDE_SLIDE = 1.4F;
    private static final float STANCE_SINK = -2;
    private static final float SWING_LIFT = 3;
    private static final float BOB_HEIGHT = 1.5F;

    private record BodyTravel(float forward, float right) {
    }

    public AbstractSpellCastingMobModel(/*ResourceLocation assetSubpath*/) {
        super(IronsSpellbooks.id("spellcastingmob"));
    }

    protected TransformStack transformStack = new TransformStack();
    private long lastRenderedInstance = -1;

    @Override
    public ResourceLocation getModelResource(AbstractSpellCastingMob object) {
        return AbstractSpellCastingMob.modelResource;
    }

    @Override
    public abstract ResourceLocation getTextureResource(AbstractSpellCastingMob mob);

    @Override
    public ResourceLocation getAnimationResource(AbstractSpellCastingMob animatable) {
        return animatable.getCurrentAnimationFile();
    }

    @Override
    public ResourceLocation[] getAnimationResourceFallbacks(AbstractSpellCastingMob animatable) {
        return new ResourceLocation[]{AbstractSpellCastingMob.animationInstantCast};
    }

    @Override
    public void handleAnimations(AbstractSpellCastingMob entity, long instanceId, AnimationState<AbstractSpellCastingMob> animationState, float partialTick) {
        var manager = entity.getAnimatableInstanceCache().getManagerForId(instanceId);
        Double currentTick = animationState.getData(DataTickets.TICK);
        double currentFrameTime = entity instanceof Entity || entity instanceof GeoReplacedEntity ? currentTick + partialTick : currentTick - manager.getFirstTickTime();
        boolean isReRender = !manager.isFirstTick() && currentFrameTime == manager.getLastUpdateTime();
        if (isReRender && instanceId == this.lastRenderedInstance)
            return;
        this.lastRenderedInstance = instanceId;
        transformStack.resetDirty();
        super.handleAnimations(entity, instanceId, animationState, partialTick);
        transformStack.popStack();
    }

    @Override
    public void setCustomAnimations(AbstractSpellCastingMob entity, long instanceId, AnimationState<AbstractSpellCastingMob> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
        if (!entity.shouldBeExtraAnimated()) {
            return;
        }
        var partialTick = animationState.getPartialTick();
        GeoBone head = this.getAnimationProcessor().getBone(PartNames.HEAD);
        GeoBone body = this.getAnimationProcessor().getBone(PartNames.BODY);
        GeoBone torso = this.getAnimationProcessor().getBone("torso");
        GeoBone rightArm = this.getAnimationProcessor().getBone(PartNames.RIGHT_ARM);
        GeoBone leftArm = this.getAnimationProcessor().getBone(PartNames.LEFT_ARM);
        GeoBone rightLeg = this.getAnimationProcessor().getBone(PartNames.RIGHT_LEG);
        GeoBone leftLeg = this.getAnimationProcessor().getBone(PartNames.LEFT_LEG);

        /*
            Head Controls
         */
        if (!entity.isAnimating() || entity.shouldAlwaysAnimateHead()) {
            transformStack.pushRotation(head,
                    Mth.lerp(partialTick, -entity.xRotO, -entity.getXRot()) * Mth.DEG_TO_RAD,
                    Mth.lerp(partialTick,
                            Mth.wrapDegrees(-entity.yHeadRotO + entity.yBodyRotO) * Mth.DEG_TO_RAD,
                            Mth.wrapDegrees(-entity.yHeadRot + entity.yBodyRot) * Mth.DEG_TO_RAD
                    ),
                    0);
        }
        Vector2f limbSwing = getLimbSwing(entity, entity.walkAnimation, partialTick);
        float limbSwingAmount = limbSwing.x;
        float limbSwingSpeed = limbSwing.y;

        /*
            Leg Controls
         */
        if (entity.isPassenger() && entity.getVehicle().shouldRiderSit()) {
            //If we are riding something, pose ourselves sitting
            transformStack.pushRotation(rightLeg,
                    1.4137167F,
                    -(float) Math.PI / 10F,
                    -0.07853982F
            );
            transformStack.pushRotation(leftLeg,
                    1.4137167F,
                    (float) Math.PI / 10F,
                    0.07853982F
            );
        } else if (!entity.isAnimating() || entity.shouldAlwaysAnimateLegs()) {
            BodyTravel travel = getBodyTravel(entity, partialTick);
            float stepPhase = limbSwingSpeed * WALK_RATE / Mth.TWO_PI;
            animateLeg(rightLeg, stepPhase, 1, travel, limbSwingAmount);
            animateLeg(leftLeg, stepPhase + 0.5F, -1, travel, limbSwingAmount);
            if (entity.bobBodyWhileWalking()) {
                float bob = (1 - Mth.cos(stepPhase * 2 * Mth.TWO_PI)) / 2;
                transformStack.pushPosition(body, 0, bob * BOB_HEIGHT * limbSwingAmount, 0);
            }
        }
        /*
            Arm Controls
         */
        if (!entity.isAnimating()) {
            transformStack.pushRotation(rightArm, Mth.cos(limbSwingSpeed * WALK_RATE + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F, 0, 0);
            transformStack.pushRotation(leftArm, Mth.cos(limbSwingSpeed * WALK_RATE) * 2.0F * limbSwingAmount * 0.5F, 0, 0);
            bobBone(rightArm, entity.tickCount + partialTick, 1);
            bobBone(leftArm, entity.tickCount + partialTick, -1);
            if (entity.isDrinkingPotion()) {
                transformStack.pushRotation(entity.isLeftHanded() ? leftArm : rightArm,
                        35 * Mth.DEG_TO_RAD,
                        (entity.isLeftHanded() ? -25 : 25) * Mth.DEG_TO_RAD,
                        (entity.isLeftHanded() ? 15 : -15) * Mth.DEG_TO_RAD
                );
            }
        }
    }

    private static BodyTravel getBodyTravel(AbstractSpellCastingMob entity, float partialTick) {
        double dx = entity.getX() - entity.xo;
        double dz = entity.getZ() - entity.zo;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-4) {
            return new BodyTravel(1, 0);
        }
        float yaw = Mth.lerp(partialTick, entity.yBodyRotO, entity.yBodyRot) * Mth.DEG_TO_RAD;
        float sin = Mth.sin(yaw);
        float cos = Mth.cos(yaw);
        return new BodyTravel(
                (float) ((-sin * dx + cos * dz) / length),
                (float) ((-cos * dx - sin * dz) / length));
    }

    private void animateLeg(GeoBone leg, float phase, int sideSign, BodyTravel travel, float amount) {
        float step = Mth.frac(phase);
        float offset;
        float lift = 0;
        if (step < STANCE_FRACTION) {
            offset = 1 - 2 * step / STANCE_FRACTION;
        } else {
            float swing = (step - STANCE_FRACTION) / (1 - STANCE_FRACTION);
            offset = -1 + 2 * swing * swing * (3 - 2 * swing);
            lift = Mth.sin(swing * Mth.PI);
        }
        float footForward = offset * travel.forward();
        float footOutward = (offset * travel.right() * sideSign + Math.abs(travel.right())) / 2;
        float footRight = footOutward * sideSign;
        float height = STANCE_SINK + (SWING_LIFT - STANCE_SINK) * lift;

        transformStack.pushRotation(leg, footForward * STRIDE_PITCH * amount, 0, footRight * SIDE_ROLL * amount);
        // GeckoLib mirrors bone position x, and the model faces -Z
        transformStack.pushPosition(leg, -footRight * SIDE_SLIDE * amount, height * amount, -footForward * STRIDE_SLIDE * amount);
    }

    protected void bobBone(GeoBone bone, float offset, float multiplier) {
        float z = multiplier * (Mth.cos(offset * 0.09F) * 0.05F + 0.05F);
        float x = multiplier * Mth.sin(offset * 0.067F) * 0.05F;
        transformStack.pushRotation(bone, x, 0, z);
    }

    /**
     * @param walkAnimationState
     * @return x: amount, y: speed
     */
    protected Vector2f getLimbSwing(AbstractSpellCastingMob entity, WalkAnimationState walkAnimationState, float partialTick) {
        float limbSwingAmount = 0;
        float limbSwingSpeed = 0;
        if (entity.isAlive()) {
            limbSwingAmount = walkAnimationState.speed(partialTick);
            limbSwingSpeed = walkAnimationState.position(partialTick);
            if (entity.isBaby()) {
                limbSwingSpeed *= 3.0F;
            }

            if (limbSwingAmount > 1.0F) {
                limbSwingAmount = 1.0F;
            }
        }
        return new Vector2f(limbSwingAmount, limbSwingSpeed);
    }
}