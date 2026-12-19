package io.redspace.ironsspellbooks.render;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.client.renderer.SubmitNodeCollector;
public class GeoSpinAttackLayer extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
    public GeoSpinAttackLayer(GeoEntityRenderer<AbstractSpellCastingMob, HumanoidGeoRenderState> renderer) { super(renderer); }
    @Override
    public void addRenderData(AbstractSpellCastingMob animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {}
    @Override
    public void submitRenderTask(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {}
}
