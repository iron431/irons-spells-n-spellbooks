package io.redspace.ironsspellbooks.spells;

import io.redspace.ironsspellbooks.registries.ComponentRegistry;

/**
 * Common constants for {@link io.redspace.skillcasting.data.cast.CastSource#type()} values.
 */
public class SpellCastSources {
    public static final String SPELLBOOK = ComponentRegistry.SPELLBOOK_CONTAINER.getId().toString();
    public static final String SCROLL = ComponentRegistry.SCROLL_CONTAINER.getId().toString();
    public static final String IMBUE = ComponentRegistry.IMBUED_SPELL_CONTAINER.getId().toString();
    public static final String DISPENSER = "dispenser";
}
