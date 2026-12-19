package io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobModel;
import net.minecraft.resources.Identifier;

public class FireBossModel extends AbstractSpellCastingMobModel {
    public static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/fire_boss/tyros.png");
    public static final Identifier TEXTURE_SOUL_MODE = IronsSpellbooks.id("textures/entity/fire_boss/tyros_soul_mode.png");
    public static final Identifier MODEL = IronsSpellbooks.id("geo/tyros");

    @Override
    public Identifier getTextureResource(AbstractSpellCastingMob mob) {
        return mob instanceof FireBossEntity boss && boss.isSoulMode() ? TEXTURE_SOUL_MODE : TEXTURE;
    }

    @Override
    public Identifier getModelResource(AbstractSpellCastingMob mob) {
        return MODEL;
    }
}
