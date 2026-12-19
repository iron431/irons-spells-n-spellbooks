package io.redspace.ironsspellbooks.entity.mobs.wizards.alchemist;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobModel;
import net.minecraft.resources.Identifier;

public class ApothecaristModel extends AbstractSpellCastingMobModel {
    public static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/apothecarist.png");
    public static final Identifier MODEL = IronsSpellbooks.id("geo/piglin_casting_mob");

    @Override
    public Identifier getModelResource(AbstractSpellCastingMob mob) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(AbstractSpellCastingMob mob) {
        return TEXTURE;
    }
}
