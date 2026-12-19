package io.redspace.ironsspellbooks.entity.mobs.wizards.cursed_armor_stand;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobModel;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.resources.Identifier;

public class CursedArmorStandModel extends AbstractSpellCastingMobModel {
    public static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/cultist.png");
    public static final Identifier MODEL = IronsSpellbooks.id("geo/armor_stand");

    @Override
    public Identifier getTextureResource(AbstractSpellCastingMob mob) {
        return ArmorStandRenderer.DEFAULT_SKIN_LOCATION;
    }

    @Override
    public Identifier getModelResource(AbstractSpellCastingMob mob) {
        return MODEL;
    }
}
