package io.redspace.ironsspellbooks.render;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.LivingEntity;

public class GeoLivingEntityRenderer<T extends LivingEntity & GeoAnimatable> extends GeoEntityRenderer<T, BasicGeoRenderState> {
    public GeoLivingEntityRenderer(EntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
    }

    @Override
    public BasicGeoRenderState createRenderState(T animatable, Void instance) {
        return new BasicGeoRenderState();
    }

    @Override
    public boolean shouldShowName(T animatable, double distanceToCameraSq) {
        float maxDistance = animatable.isCrouching() ? 32.0F : 64.0F;
        return distanceToCameraSq < maxDistance * maxDistance && animatable.isCustomNameVisible();
    }
}
