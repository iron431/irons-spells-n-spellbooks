package io.redspace.ironsspellbooks.entity.spells.scapegoat;

import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import io.redspace.ironsspellbooks.render.GeoLivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.LightCoordsUtil;

public class ScapegoatRenderer extends GeoLivingEntityRenderer<ScapegoatEntity> {
    public ScapegoatRenderer(EntityRendererProvider.Context context) {
        super(context, new ScapegoatModel());
        this.shadowRadius = .7f;
        this.shadowStrength = .4f;
    }

    @Override
    public void addRenderData(ScapegoatEntity entity, Void instance, BasicGeoRenderState state, float partialTick) {
        super.addRenderData(entity, instance, state, partialTick);
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
    }
}
