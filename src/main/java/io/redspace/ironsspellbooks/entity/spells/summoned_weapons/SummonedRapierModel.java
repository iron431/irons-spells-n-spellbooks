package io.redspace.ironsspellbooks.entity.spells.summoned_weapons;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class SummonedRapierModel extends GeoModel<SummonedWeaponEntity> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/summoned_weapons/summoned_rapier.png");
    public static final Identifier MODEL = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "geo/summoned_rapier");
    public static final Identifier ANIMATIONS = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "summoned_weapon_animations");

    @Override
    public Identifier getModelResource(com.geckolib.renderer.base.GeoRenderState state) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(com.geckolib.renderer.base.GeoRenderState state) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(SummonedWeaponEntity animatable) {
        return ANIMATIONS;
    }
}
