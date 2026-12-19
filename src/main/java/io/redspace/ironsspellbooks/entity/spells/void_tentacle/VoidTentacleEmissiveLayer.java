package io.redspace.ironsspellbooks.entity.spells.void_tentacle;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
public class VoidTentacleEmissiveLayer extends GeoRenderLayer<VoidTentacle, Void, BasicGeoRenderState> {
    public static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/void_tentacle/void_tentacle_emissive.png");

    public VoidTentacleEmissiveLayer(GeoEntityRenderer<VoidTentacle, BasicGeoRenderState> renderer) {
        super(renderer);
    }

    @Override
    public void addRenderData(VoidTentacle animatable, Void instance, BasicGeoRenderState state, float partialTick) {
    }

    @Override
    public void submitRenderTask(RenderPassInfo<BasicGeoRenderState> info, SubmitNodeCollector collector) {
        getRenderer().submitRenderTasks(info, collector.order(0), RenderTypes.eyes(TEXTURE));
    }
}
