package io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss;

import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.layer.GeoRenderLayer;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;

/** Temporarily no-op while the legacy buffer-based flame geometry is ported to SubmitNodeCollector. */
public class FireBossFlameLayer extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
    public FireBossFlameLayer(GeoRenderer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> renderer) {
        super(renderer);
    }
}
