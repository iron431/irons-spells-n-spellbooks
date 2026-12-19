package io.redspace.ironsspellbooks.entity.spells.scapegoat;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.resources.Identifier;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class ScapegoatModel extends DefaultedEntityGeoModel<ScapegoatEntity> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/scapegoat.png");
    private static final Identifier MODEL = IronsSpellbooks.id("geo/scapegoat");
    public static final Identifier ANIMS = IronsSpellbooks.id("scapegoat_animations");

    public ScapegoatModel() {
        super(IronsSpellbooks.id("spellcastingmob"));
    }

    @Override public Identifier getTextureResource(com.geckolib.renderer.base.GeoRenderState state) { return TEXTURE; }
    @Override public Identifier getModelResource(com.geckolib.renderer.base.GeoRenderState state) { return MODEL; }
    @Override public Identifier getAnimationResource(ScapegoatEntity animatable) { return ANIMS; }
}
