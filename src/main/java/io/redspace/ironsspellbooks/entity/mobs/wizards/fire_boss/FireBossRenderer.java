package io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss;

import com.geckolib.constant.dataticket.DataTicket;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class FireBossRenderer extends AbstractSpellCastingMobRenderer {
    private static final DataTicket<FireBossEntity> FIRE_BOSS =
            DataTicket.create("irons_spellbooks:fire_boss", FireBossEntity.class);

    public FireBossRenderer(EntityRendererProvider.Context context) {
        super(context, new FireBossModel());
        this.shadowRadius = 0.65f;
        getRenderLayers().add(new FireBossSoulLayer(this));
        getRenderLayers().add(new FireBossFlameLayer(this));
        getRenderLayers().add(new FireBossFireballChargeLayer(this, context));
    }

    @Override
    public void addRenderData(io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob animatable,
                              Void instance, HumanoidGeoRenderState state, float partialTick) {
        super.addRenderData(animatable, instance, state, partialTick);
        if (animatable instanceof FireBossEntity boss) state.addGeckolibData(FIRE_BOSS, boss);
    }

    @Override
    public RenderType getRenderType(HumanoidGeoRenderState state, Identifier texture) {
        FireBossEntity boss = state.getGeckolibData(FIRE_BOSS);
        if (state.isInvisible || boss != null && (boss.isDeadOrDying() || boss.isSpawning() || boss.isDespawning())) {
            return RenderTypes.entityTranslucent(texture);
        }
        return super.getRenderType(state, texture);
    }

    @Override
    public int getPackedOverlay(io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob animatable,
                                Void instance, float partialTick, float whiteOverlayProgress) {
        return OverlayTexture.NO_OVERLAY;
    }

    @Override
    protected float getDeathMaxRotation(com.geckolib.renderer.base.GeoRenderState state) {
        return 0;
    }
}
