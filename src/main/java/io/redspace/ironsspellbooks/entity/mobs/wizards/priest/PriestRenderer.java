package io.redspace.ironsspellbooks.entity.mobs.wizards.priest;

import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public class PriestRenderer extends AbstractSpellCastingMobRenderer {
    public PriestRenderer(EntityRendererProvider.Context context) {
        super(context, new PriestModel());
    }

    @Override
    public void addRenderData(AbstractSpellCastingMob animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
        super.addRenderData(animatable, instance, state, partialTick);
        if (animatable instanceof PriestEntity priest) {
            state.addGeckolibData(PriestModel.UNHAPPY, priest.isUnhappy());
            state.addGeckolibData(PriestModel.EXTRA_ANIMATION, priest.shouldBeExtraAnimated());
        }
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<HumanoidGeoRenderState> info, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(info, snapshots);
        if (Minecraft.getInstance().isPaused()
                || !info.getOrDefaultGeckolibData(PriestModel.UNHAPPY, false)
                || !info.getOrDefaultGeckolibData(PriestModel.EXTRA_ANIMATION, false)) return;
        float age = info.renderState().ageInTicks;
        snapshots.ifPresent(PartNames.HEAD, head -> {
            head.setRotZ(0.3F * Mth.sin(0.45F * age));
            head.setRotX(-0.4F);
        });
    }
}