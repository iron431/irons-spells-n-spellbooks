package io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidRenderer;
import io.redspace.ironsspellbooks.entity.mobs.dead_king_boss.DeadKingBoss;
import io.redspace.ironsspellbooks.entity.mobs.wizards.cursed_armor_stand.CursedArmorStandEntity;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.render.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;

import static io.redspace.ironsspellbooks.render.EnergySwirlLayer.CHARGE_TEXTURE;
import static io.redspace.ironsspellbooks.render.EnergySwirlLayer.EVASION_TEXTURE;

public abstract class AbstractSpellCastingMobRenderer extends HumanoidRenderer<AbstractSpellCastingMob> {
    protected static final DataTicket<AbstractSpellCastingMob> MOB_ENTITY =
            DataTicket.create("irons_spellbooks:spellcasting_mob_entity", AbstractSpellCastingMob.class);

    public AbstractSpellCastingMobRenderer(EntityRendererProvider.Context renderManager, AbstractSpellCastingMobModel model) {
        this(renderManager, model, true);
    }

    protected AbstractSpellCastingMobRenderer(EntityRendererProvider.Context renderManager, AbstractSpellCastingMobModel model, boolean renderArmorLayer) {
        super(renderManager, model, renderArmorLayer);
        this.shadowRadius = 0.5f;
        //this.addLayer(new GeoEvasionLayer(this));
        getRenderLayers().add(new EnergySwirlLayer.Geo(this, EVASION_TEXTURE, MobEffectRegistry.EVASION));
        getRenderLayers().add(new EnergySwirlLayer.Geo(this, CHARGE_TEXTURE, MobEffectRegistry.CHARGED));
        getRenderLayers().add(new ChargeSpellLayer.Geo(this));
        getRenderLayers().add(new GlowingEyesLayer.Geo(this));
        getRenderLayers().add(new SpellTargetingLayer.Geo(this));
        getRenderLayers().add(new EchoingStrikesHologramLayer.Geo(this));
        getRenderLayers().add(new GeoSpinAttackLayer(this));
    }

    @Override
    public void addRenderData(AbstractSpellCastingMob animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
        super.addRenderData(animatable, instance, state, partialTick);
        state.addGeckolibData(MOB_ENTITY, animatable);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<HumanoidGeoRenderState> info, BoneSnapshots bones) {
        super.adjustModelBonesForRender(info, bones);
        AbstractSpellCastingMob mob = info.getGeckolibData(MOB_ENTITY);
        if (mob == null || mob instanceof DeadKingBoss
                || mob instanceof CursedArmorStandEntity stand && stand.isArmorStandFrozen()) {
            return;
        }
        applyOriginalHumanoidPose(mob, info.renderState().getPartialTick(), bones);
    }

    /**
     * GeckoLib 4's AbstractSpellCastingMobModel applied this procedural pose after
     * keyframe animations. In GeckoLib 5 / Minecraft 26.3 the equivalent must be
     * applied to the per-render bone snapshots instead of shared model bones.
     */
    protected static void applyOriginalHumanoidPose(AbstractSpellCastingMob entity, float partialTick, BoneSnapshots bones) {
        if (!entity.shouldBeExtraAnimated()) {
            return;
        }

        if (!entity.isAnimating() || entity.shouldAlwaysAnimateHead()) {
            float pitch = Mth.lerp(partialTick, -entity.xRotO, -entity.getXRot()) * Mth.DEG_TO_RAD;
            float yaw = Mth.lerp(partialTick,
                    Mth.wrapDegrees(-entity.yHeadRotO + entity.yBodyRotO) * Mth.DEG_TO_RAD,
                    Mth.wrapDegrees(-entity.yHeadRot + entity.yBodyRot) * Mth.DEG_TO_RAD);
            addPoseRotation(bones, PartNames.HEAD, pitch, yaw, 0);
        }

        float limbSwingAmount = 0;
        float limbSwingSpeed = 0;
        if (entity.isAlive()) {
            limbSwingAmount = entity.walkAnimation.speed(partialTick);
            limbSwingSpeed = entity.walkAnimation.position(partialTick);
            if (entity.isBaby()) {
                limbSwingSpeed *= 3.0F;
            }
            limbSwingAmount = Math.min(limbSwingAmount, 1.0F);
        }

        if (entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit()) {
            addPoseRotation(bones, PartNames.RIGHT_LEG, 1.4137167F, -(float) Math.PI / 10F, -0.07853982F);
            addPoseRotation(bones, PartNames.LEFT_LEG, 1.4137167F, (float) Math.PI / 10F, 0.07853982F);
        } else if (!entity.isAnimating() || entity.shouldAlwaysAnimateLegs()) {
            float strength = .75f;
            Vec3 facing = entity.getForward().multiply(1, 0, 1).normalize();
            Vec3 momentum = entity.getDeltaMovement().multiply(1, 0, 1).normalize();
            Vec3 facingOrth = new Vec3(-facing.z, 0, facing.x);
            float directionForward = (float) facing.dot(momentum);
            float directionSide = (float) facingOrth.dot(momentum) * .35f;
            float rightLateral = -Mth.sin(limbSwingSpeed * 0.6662F) * 4 * limbSwingAmount;
            float leftLateral = -Mth.sin(limbSwingSpeed * 0.6662F - Mth.PI) * 4 * limbSwingAmount;

            addPosePosition(bones, PartNames.RIGHT_LEG, rightLateral * directionSide,
                    Mth.cos(limbSwingSpeed * 0.6662F) * 4 * strength * limbSwingAmount,
                    rightLateral * directionForward);
            addPoseRotation(bones, PartNames.RIGHT_LEG,
                    Mth.cos(limbSwingSpeed * 0.6662F) * 1.4F * limbSwingAmount * strength, 0, 0);

            addPosePosition(bones, PartNames.LEFT_LEG, leftLateral * directionSide,
                    Mth.cos(limbSwingSpeed * 0.6662F - Mth.PI) * 4 * strength * limbSwingAmount,
                    leftLateral * directionForward);
            addPoseRotation(bones, PartNames.LEFT_LEG,
                    Mth.cos(limbSwingSpeed * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount * strength, 0, 0);

            if (entity.bobBodyWhileWalking()) {
                addPosePosition(bones, PartNames.BODY, 0,
                        Mth.abs(Mth.cos((limbSwingSpeed * 1.2662F - Mth.PI * .5f) * .5f))
                                * 2 * strength * limbSwingAmount,
                        0);
            }
        }

        if (!entity.isAnimating()) {
            addPoseRotation(bones, PartNames.RIGHT_ARM,
                    Mth.cos(limbSwingSpeed * 0.6662F + Mth.PI) * 2.0F * limbSwingAmount * 0.5F, 0, 0);
            addPoseRotation(bones, PartNames.LEFT_ARM,
                    Mth.cos(limbSwingSpeed * 0.6662F) * 2.0F * limbSwingAmount * 0.5F, 0, 0);

            float animationTime = entity.tickCount + partialTick;
            addPoseRotation(bones, PartNames.RIGHT_ARM,
                    Mth.sin(animationTime * 0.067F) * 0.05F, 0,
                    Mth.cos(animationTime * 0.09F) * 0.05F + 0.05F);
            addPoseRotation(bones, PartNames.LEFT_ARM,
                    -Mth.sin(animationTime * 0.067F) * 0.05F, 0,
                    -(Mth.cos(animationTime * 0.09F) * 0.05F + 0.05F));

            if (entity.isDrinkingPotion()) {
                boolean leftHanded = entity.isLeftHanded();
                addPoseRotation(bones, leftHanded ? PartNames.LEFT_ARM : PartNames.RIGHT_ARM,
                        35 * Mth.DEG_TO_RAD,
                        (leftHanded ? -25 : 25) * Mth.DEG_TO_RAD,
                        (leftHanded ? 15 : -15) * Mth.DEG_TO_RAD);
            }
        }
    }

    protected static void addPoseRotation(BoneSnapshots bones, String boneName, float x, float y, float z) {
        bones.get(boneName).ifPresent(snapshot -> snapshot.setRotation(
                wrapPoseRadians(snapshot.getRotX() + x),
                wrapPoseRadians(snapshot.getRotY() + y),
                wrapPoseRadians(snapshot.getRotZ() + z)));
    }

    protected static void addPosePosition(BoneSnapshots bones, String boneName, float x, float y, float z) {
        bones.get(boneName).ifPresent(snapshot -> snapshot.setTranslation(
                snapshot.getTranslateX() + x,
                snapshot.getTranslateY() + y,
                snapshot.getTranslateZ() + z));
    }

    protected static float wrapPoseRadians(float value) {
        float twoPi = 6.2831f;
        float pi = 3.14155f;
        float wrapped = value % twoPi;
        if (wrapped >= pi) wrapped -= twoPi;
        if (wrapped < -pi) wrapped += twoPi;
        return wrapped;
    }

    public static ItemStack makePotion(AbstractSpellCastingMob entity) {
        ItemStack healthPotion = new ItemStack(Items.POTION);
        return Utils.setPotion(healthPotion, entity.isInvertedHealAndHarm() ? Potions.HARMING : Potions.HEALING);
    }
}
