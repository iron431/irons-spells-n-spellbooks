package io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss;

import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.layer.GeoRenderLayer;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;

import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Temporarily no-op while the legacy model-part effect is ported to SubmitNodeCollector. */
public class FireBossFireballChargeLayer extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
    public FireBossFireballChargeLayer(GeoRenderer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> renderer,
                                       EntityRendererProvider.Context context) {
        super(renderer);
    }
}
