package io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss;

import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.layer.GeoRenderLayer;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;

/** Temporarily no-op while the legacy buffer-based effect is ported to SubmitNodeCollector. */
public class FireBossSoulLayer extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
    public FireBossSoulLayer(GeoRenderer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> renderer) {
        super(renderer);
    }
}
