package io.redspace.ironsspellbooks.entity.mobs.wizards.alchemist;

import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public class ApothecaristRenderer extends AbstractSpellCastingMobRenderer {
    private static final float TILT = 10 * Mth.DEG_TO_RAD;
    private static final float FORWARD_Z = Mth.sin(TILT) * -12;

    public ApothecaristRenderer(EntityRendererProvider.Context context) {
        super(context, new ApothecaristModel());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<HumanoidGeoRenderState> info, BoneSnapshots bones) {
        super.adjustModelBonesForRender(info, bones);
        AbstractSpellCastingMob entity = info.getGeckolibData(MOB_ENTITY);
        if (!(entity instanceof ApothecaristEntity apothecarist)) {
            return;
        }

        // Restore the Apothecarist's original forward-leaning piglin proportions.
        addPosePosition(bones, "head", 0, 0, FORWARD_Z);
        addPosePosition(bones, "right_arm", 0, 0, FORWARD_Z);
        addPosePosition(bones, "left_arm", 0, 0, FORWARD_Z);
        addPosePosition(bones, "torso", 0, 0, FORWARD_Z);
        addPoseRotation(bones, "torso", -TILT, 0, 0);
        addPosePosition(bones, "right_leg", 0, 0, FORWARD_Z);
        addPosePosition(bones, "left_leg", 0, 0, 1);

        float partialTick = info.renderState().getPartialTick();
        if (apothecarist.getSwingTime() > 0) {
            float rotation = Mth.lerp((apothecarist.getSwingTime() - partialTick) / 10f, 0, Mth.PI);
            addPoseRotation(bones, "right_arm", rotation, 0, 0);
        }

        float limbAmount = apothecarist.isAlive()
                ? Math.min(apothecarist.walkAnimation.speed(partialTick), 1.0F) : 0;
        float limbSpeed = apothecarist.isAlive()
                ? apothecarist.walkAnimation.position(partialTick) : 0;
        if (apothecarist.isBaby()) {
            limbSpeed *= 3.0F;
        }
        float earSwing = Mth.cos(limbSpeed * 0.6662F + Mth.PI) * 2.0F * limbAmount * 0.5F;
        earSwing = earSwing * .3f + Mth.PI * .08f;
        addPoseRotation(bones, "left_ear", 0, 0, -earSwing);
        addPoseRotation(bones, "right_ear", 0, 0, earSwing);
    }

    @Override
    public void preRenderPass(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {
        info.poseStack().translate(0, 0, -0.0825f);
        super.preRenderPass(info, collector);
    }
}
