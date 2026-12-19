package io.redspace.ironsspellbooks.entity.mobs.wizards.priest;

import com.geckolib.constant.dataticket.DataTicket;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobModel;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public class PriestModel extends AbstractSpellCastingMobModel {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/priest/priest.png");
    public static final Identifier TEXTURE_ARMOR = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/priest/priest_armored.png");
    public static final Identifier MODEL = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "geo/archevoker");
    public static final DataTicket<Boolean> UNHAPPY = DataTicket.create("irons_spellbooks:priest_unhappy", Boolean.class);
    public static final DataTicket<Boolean> EXTRA_ANIMATION = DataTicket.create("irons_spellbooks:priest_extra_animation", Boolean.class);

    @Override
    public Identifier getModelResource(AbstractSpellCastingMob object) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(AbstractSpellCastingMob object) {
        return object.getItemBySlot(EquipmentSlot.HEAD).is(ItemRegistry.PRIEST_HELMET.get()) ? TEXTURE_ARMOR : TEXTURE;
    }
}