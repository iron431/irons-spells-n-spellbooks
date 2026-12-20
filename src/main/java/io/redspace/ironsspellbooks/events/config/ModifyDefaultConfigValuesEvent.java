package io.redspace.ironsspellbooks.events.config;

import io.redspace.ironsspellbooks.config.spell_config.SpellConfigHolder;
import io.redspace.ironsspellbooks.config.spell_config.SpellConfigParameter;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import net.neoforged.bus.api.Event;

public class ModifyDefaultConfigValuesEvent extends Event {

    private final AbstractSpell spell;
    private final SpellConfigHolder config;

    public ModifyDefaultConfigValuesEvent(AbstractSpell spell, SpellConfigHolder spellConfigHolder) {
        this.spell = spell;
        this.config = spellConfigHolder;
    }

    public <T> void setDefaultValue(SpellConfigParameter<T> type, T value) {
        config.setDefaultValue(type, value);
    }

    public AbstractSpell getSpell() {
        return spell;
    }
}
