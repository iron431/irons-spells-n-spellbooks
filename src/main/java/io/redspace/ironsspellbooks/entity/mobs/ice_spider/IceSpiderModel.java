package io.redspace.ironsspellbooks.entity.mobs.ice_spider;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class IceSpiderModel extends DefaultedEntityGeoModel<IceSpiderEntity> {
    public static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/ice_spider/ice_spider.png");
    public static final Identifier MODEL = IronsSpellbooks.id("geo/ice_spider");
    public static final Identifier ANIMATION = IronsSpellbooks.id("ice_spider");

    public IceSpiderModel() {
        super(IronsSpellbooks.id("spellcastingmob"));
    }

    @Override
    public Identifier getModelResource(com.geckolib.renderer.base.GeoRenderState state) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(com.geckolib.renderer.base.GeoRenderState state) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(IceSpiderEntity animatable) {
        return ANIMATION;
    }
}
