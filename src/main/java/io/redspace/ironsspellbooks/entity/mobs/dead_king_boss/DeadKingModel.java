package io.redspace.ironsspellbooks.entity.mobs.dead_king_boss;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobModel;
import net.minecraft.resources.Identifier;

public class DeadKingModel extends AbstractSpellCastingMobModel {
    public static final Identifier TEXTURE_NORMAL = IronsSpellbooks.id("textures/entity/dead_king/dead_king.png");
    public static final Identifier TEXTURE_CORPSE = IronsSpellbooks.id("textures/entity/dead_king/dead_king_resting.png");
    public static final Identifier TEXTURE_ENRAGED = IronsSpellbooks.id("textures/entity/dead_king/dead_king_enraged.png");
    public static final Identifier TEXTURE_NORMAL_OMINOUS = IronsSpellbooks.id("textures/entity/dead_king/ominous/dead_king_ominous.png");
    public static final Identifier TEXTURE_ENRAGED_OMINOUS = IronsSpellbooks.id("textures/entity/dead_king/ominous/dead_king_enraged_ominous.png");
    public static final Identifier MODEL = IronsSpellbooks.id("geo/dead_king");

    @Override
    public Identifier getTextureResource(AbstractSpellCastingMob entity) {
        if (entity instanceof DeadKingBoss boss) {
            boolean enraged = boss.isPhase(DeadKingBoss.Phases.FinalPhase);
            if (boss.isOminous()) return enraged ? TEXTURE_ENRAGED_OMINOUS : TEXTURE_NORMAL_OMINOUS;
            return enraged ? TEXTURE_ENRAGED : TEXTURE_NORMAL;
        }
        return TEXTURE_CORPSE;
    }

    @Override
    public Identifier getModelResource(AbstractSpellCastingMob entity) {
        return MODEL;
    }
}
