package io.redspace.ironsspellbooks.damage;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

public final class ISSDamageTypeTags {
    private ISSDamageTypeTags() {}
    private static TagKey<DamageType> create(String name) {
        return TagKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, name));
    }
    public static final TagKey<DamageType> BYPASS_EVASION = create("bypass_evasion");
    public static final TagKey<DamageType> LONG_CAST_IGNORE = create("long_cast_ignore");
    public static final TagKey<DamageType> FIRE_MAGIC = create("fire_magic");
    public static final TagKey<DamageType> ICE_MAGIC = create("ice_magic");
    public static final TagKey<DamageType> LIGHTNING_MAGIC = create("lightning_magic");
    public static final TagKey<DamageType> HOLY_MAGIC = create("holy_magic");
    public static final TagKey<DamageType> ENDER_MAGIC = create("ender_magic");
    public static final TagKey<DamageType> BLOOD_MAGIC = create("blood_magic");
    public static final TagKey<DamageType> EVOCATION_MAGIC = create("evocation_magic");
    public static final TagKey<DamageType> ELDRITCH_MAGIC = create("eldritch_magic");
    public static final TagKey<DamageType> NATURE_MAGIC = create("nature_magic");
}