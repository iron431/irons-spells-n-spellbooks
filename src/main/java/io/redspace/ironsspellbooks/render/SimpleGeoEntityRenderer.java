package io.redspace.ironsspellbooks.render;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;

/** Shared GeckoLib renderer base for non-humanoid entities on the 26.3 state pipeline. */
public abstract class SimpleGeoEntityRenderer<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T, BasicGeoRenderState> {
    protected SimpleGeoEntityRenderer(EntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
    }

    @Override
    public BasicGeoRenderState createRenderState(T animatable, Void instance) {
        return new BasicGeoRenderState();
    }
}
