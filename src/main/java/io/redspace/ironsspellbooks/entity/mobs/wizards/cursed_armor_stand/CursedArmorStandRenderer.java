package io.redspace.ironsspellbooks.entity.mobs.wizards.cursed_armor_stand;

import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import io.redspace.ironsspellbooks.util.DefaultBipedBoneIdents;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public class CursedArmorStandRenderer extends AbstractSpellCastingMobRenderer {
    public CursedArmorStandRenderer(EntityRendererProvider.Context context) {
        super(context, new CursedArmorStandModel());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<HumanoidGeoRenderState> info, BoneSnapshots bones) {
        super.adjustModelBonesForRender(info, bones);
        var mob = info.getGeckolibData(MOB_ENTITY);
        if (!(mob instanceof CursedArmorStandEntity stand) || !stand.isArmorStandFrozen()) {
            return;
        }

        float degrees = Mth.DEG_TO_RAD;
        switch (stand.getArmorstandPose()) {
            case DEFAULT -> {
                addPoseRotation(bones, "left_arm", 10 * degrees, 0, -10 * degrees);
                addPoseRotation(bones, "right_arm", 15 * degrees, 0, 10 * degrees);
                addPoseRotation(bones, "left_leg", -1 * degrees, 0, -1 * degrees);
                addPoseRotation(bones, "right_leg", 1 * degrees, 0, 1 * degrees);
            }
            case KNEELING -> {
                addPosePosition(bones, "right_leg", 0, 2, -3);
                addPoseRotation(bones, "right_leg", -52.5f * degrees, 0, 0);
                addPosePosition(bones, "left_leg", degrees, 6, -4);
                addPoseRotation(bones, "right_arm", 90 * degrees, 45 * degrees, 90 * degrees);
                addPoseRotation(bones, "left_arm", 45 * degrees, 0, 0);
                addPoseRotation(bones, "head", -45 * degrees, 0, 0);
                addPoseRotation(bones, "torso", -10 * degrees, 0, 0);
                addPosePosition(bones, "body", 0, -6, 0);
            }
            case HEROIC -> {
                addPoseRotation(bones, "right_arm", 132.5f * degrees, 0, 0);
                addPoseRotation(bones, "left_arm", -20f * degrees, 0, 0);
                addPoseRotation(bones, "left_leg", -12f * degrees, 0, 0);
                addPosePosition(bones, "right_leg", 0, 0, -2);
                addPoseRotation(bones, "head", 25 * degrees, 0, 0);
            }
            case STOIC -> {
                addPoseRotation(bones, "right_arm", 80 * degrees, 35 * degrees, 0);
                addPoseRotation(bones, "left_arm", 80 * degrees, -35 * degrees, 0);
                addPoseRotation(bones, DefaultBipedBoneIdents.RIGHT_HAND_BONE_IDENT, 0, 90 * degrees, 0);
                addPoseRotation(bones, "right_leg", 0, -1 * degrees, 0);
                addPoseRotation(bones, "left_leg", 0, 1 * degrees, 0);
            }
        }

        float partialTick = info.renderState().getPartialTick();
        if (stand.helmetJiggle > 0) {
            float f = elastic(1f - ((stand.helmetJiggle - partialTick) / CursedArmorStandEntity.JIGGLE_TIME));
            addPoseRotation(bones, DefaultBipedBoneIdents.HEAD_ARMOR_BONE_IDENT, 0, f, 0);
        }
        if (stand.chestJiggle > 0) {
            float f = elastic(1 - (stand.chestJiggle - partialTick) / CursedArmorStandEntity.JIGGLE_TIME);
            addPoseRotation(bones, DefaultBipedBoneIdents.BODY_ARMOR_BONE_IDENT, 0, f, 0);
            addPoseRotation(bones, DefaultBipedBoneIdents.RIGHT_ARM_ARMOR_BONE_IDENT, 0, f * .75f, 0);
            addPoseRotation(bones, DefaultBipedBoneIdents.LEFT_ARM_ARMOR_BONE_IDENT, 0, -f * .75f, 0);
        }
        if (stand.legJiggle > 0) {
            float f = elastic(1 - (stand.legJiggle - partialTick) / CursedArmorStandEntity.JIGGLE_TIME);
            addPoseRotation(bones, DefaultBipedBoneIdents.RIGHT_LEG_ARMOR_BONE_IDENT, 0, -f * .75f, 0);
            addPoseRotation(bones, DefaultBipedBoneIdents.LEFT_LEG_ARMOR_BONE_IDENT, 0, f * .75f, 0);
            addPoseRotation(bones, DefaultBipedBoneIdents.RIGHT_LEG_ARMOR_BONE_2_IDENT, 0, -f * .75f, 0);
            addPoseRotation(bones, DefaultBipedBoneIdents.LEFT_LEG_ARMOR_BONE_2_IDENT, 0, f * .75f, 0);
        }
        if (stand.bootJiggle > 0) {
            float f = elastic(1 - (stand.bootJiggle - partialTick) / CursedArmorStandEntity.JIGGLE_TIME);
            addPoseRotation(bones, DefaultBipedBoneIdents.RIGHT_FOOT_ARMOR_BONE_IDENT, 0, -f * .75f, 0);
            addPoseRotation(bones, DefaultBipedBoneIdents.LEFT_FOOT_ARMOR_BONE_IDENT, 0, f * .75f, 0);
            addPoseRotation(bones, DefaultBipedBoneIdents.RIGHT_FOOT_ARMOR_BONE_2_IDENT, 0, -f * .75f, 0);
            addPoseRotation(bones, DefaultBipedBoneIdents.LEFT_FOOT_ARMOR_BONE_2_IDENT, 0, f * .75f, 0);
        }
    }

    private static float elastic(float f) {
        float value = (float) (Math.pow(2, -10 * f)
                * Mth.cos((10 * f - 0.75f) * 2 * .6f * Mth.PI / 3)) * .2f;
        return Math.abs(value) < 0.001 ? 0 : value;
    }
}
