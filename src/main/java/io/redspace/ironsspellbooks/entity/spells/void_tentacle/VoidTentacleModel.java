package io.redspace.ironsspellbooks.entity.spells.void_tentacle;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.model.GeoModel;


public class VoidTentacleModel extends GeoModel<VoidTentacle> {
    public static final Identifier modelResource = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "geo/void_tentacle");
    public static final Identifier textureResource = IronsSpellbooks.id("textures/entity/void_tentacle/void_tentacle.png");
    public static final Identifier animationResource = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "void_tentacle_animations");
    public static final DataTicket<Float> ANIMATION_SEED = DataTicket.create("irons_spellbooks:void_tentacle_seed", Float.class);
    public static final DataTicket<Float> ANIMATION_TIME = DataTicket.create("irons_spellbooks:void_tentacle_time", Float.class);

    @Override
    public Identifier getModelResource(com.geckolib.renderer.base.GeoRenderState state) {
        return modelResource;
    }

    @Override
    public Identifier getTextureResource(com.geckolib.renderer.base.GeoRenderState state) {
        return textureResource;
    }

    @Override
    public Identifier getAnimationResource(VoidTentacle animatable) {
        return animationResource;
    }
}