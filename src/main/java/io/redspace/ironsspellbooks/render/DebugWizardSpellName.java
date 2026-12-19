package io.redspace.ironsspellbooks.render;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
public class DebugWizardSpellName extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
    private final Font font;

    public DebugWizardSpellName(GeoEntityRenderer<AbstractSpellCastingMob, HumanoidGeoRenderState> renderer) {
        super(renderer);
        this.font = Minecraft.getInstance().font;
    }

    @Override
    public void addRenderData(AbstractSpellCastingMob animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
    }

    @Override
    public void submitRenderTask(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {
        // Debug spell-name text rendering remains disabled; the legacy immediate GUI path was removed in 26.3.
    }
}
