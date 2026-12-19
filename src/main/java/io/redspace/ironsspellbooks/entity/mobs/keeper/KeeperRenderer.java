package io.redspace.ironsspellbooks.entity.mobs.keeper;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class KeeperRenderer extends AbstractSpellCastingMobRenderer {
    static final DataTicket<AbstractSpellCastingMob> ENTITY =
            DataTicket.create("irons_spellbooks:keeper_entity", AbstractSpellCastingMob.class);

    public KeeperRenderer(EntityRendererProvider.Context context) {
        super(context, new KeeperModel());
        this.shadowRadius = 0.65f;
    }

    @Override
    public void addRenderData(AbstractSpellCastingMob animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
        super.addRenderData(animatable, instance, state, partialTick);
        state.addGeckolibData(ENTITY, animatable);
    }

    @Override
    public void preRenderPass(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {
        info.poseStack().scale(1.3f, 1.3f, 1.3f);
        super.preRenderPass(info, collector);
    }

    @Override
    public RenderType getRenderType(HumanoidGeoRenderState state, Identifier texture) {
        return state.isInvisible ? RenderTypes.entityTranslucent(texture) : RenderTypes.entityCutout(texture);
    }

    @Override
    public int getPackedOverlay(AbstractSpellCastingMob animatable, Void instance, float partialTick, float whiteOverlayProgress) {
        return OverlayTexture.pack(OverlayTexture.u(0.0f), OverlayTexture.v(animatable.deathTime > 0));
    }

    @Override
    public int getRenderColor(AbstractSpellCastingMob animatable, Void instance, float partialTick) {
        if (animatable instanceof KeeperEntity keeper && keeper.isRising()) {
            float alpha = (KeeperEntity.RISE_ANIM_TIME - keeper.riseAnimTick + 1) / (float)KeeperEntity.RISE_ANIM_TIME;
            return ARGB.color((int)(Math.max(0, Math.min(1, alpha)) * 255), 255, 255, 255);
        }
        return -1;
    }
}
