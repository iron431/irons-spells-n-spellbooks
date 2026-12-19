package io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.resources.Identifier;

public abstract class AbstractSpellCastingMobModel extends DefaultedEntityGeoModel<AbstractSpellCastingMob> {
    private static final DataTicket<AbstractSpellCastingMob> MOB =
            DataTicket.create("irons_spellbooks:spellcasting_mob", AbstractSpellCastingMob.class);

    public AbstractSpellCastingMobModel() {
        super(IronsSpellbooks.id("spellcastingmob"));
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        AbstractSpellCastingMob mob = state.getGeckolibData(MOB);
        return mob == null ? AbstractSpellCastingMob.modelResource : getModelResource(mob);
    }

    public Identifier getModelResource(AbstractSpellCastingMob mob) { return AbstractSpellCastingMob.modelResource; }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        AbstractSpellCastingMob mob = state.getGeckolibData(MOB);
        return mob == null ? AbstractSpellCastingMob.modelResource : getTextureResource(mob);
    }

    public abstract Identifier getTextureResource(AbstractSpellCastingMob mob);

    @Override
    public Identifier getAnimationResource(AbstractSpellCastingMob animatable) {
        return AbstractSpellCastingMob.animationInstantCast;
    }

    @Override
    public void addAdditionalStateData(AbstractSpellCastingMob animatable, Object instance, GeoRenderState renderState) {
        renderState.addGeckolibData(MOB, animatable);
    }
}
