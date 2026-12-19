package io.redspace.ironsspellbooks.entity.spells;


import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import io.redspace.ironsspellbooks.player.SpinAttackType;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class SpinAttackModel extends GeoModel<AbstractSpellCastingMob> {
    public static final Identifier FIRE_TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/fire_riptide.png");
    public static final Identifier LIGHTNING_TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/lightning_riptide.png");
    public static final Identifier DEFAULT_TEXTURE = Identifier.withDefaultNamespace("textures/entity/trident_riptide.png");

    private static final Identifier MODEL = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "geo/spin_attack_model");

    public static final DataTicket<SpinAttackType> SPIN_ATTACK_TYPE = DataTickets.create("spin_attack_type", SpinAttackType.class);

    public SpinAttackModel() {
    }

    @Override
    public Identifier getTextureResource(com.geckolib.renderer.base.GeoRenderState state) {
        return state.getOrDefaultGeckolibData(SPIN_ATTACK_TYPE, SpinAttackType.RIPTIDE).textureId();
    }

    @Override
    public Identifier getAnimationResource(AbstractSpellCastingMob animatable) {
        return null;
    }

    @Override
    public Identifier getModelResource(com.geckolib.renderer.base.GeoRenderState state) {
        return MODEL;
    }

}