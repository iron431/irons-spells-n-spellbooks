package io.redspace.ironsspellbooks.item;

import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookSkillContainer;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import io.redspace.skillcasting.data.skill.SkillData;
import io.redspace.skillcasting.registry.SkillcastingAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class EvokerSpellBook extends SpellBook {
    public EvokerSpellBook(Properties properties) {
        super(properties.component(ComponentRegistry.SPELLBOOK_CONTAINER, SpellbookSkillContainer.create(
                7,
                new SkillData(SpellRegistry.FANG_STRIKE_SPELL, 6, true),
                new SkillData(SpellRegistry.FANG_WARD_SPELL, 4, true),
                new SkillData(SpellRegistry.SUMMON_VEX_SPELL, 4, true)

        )));
        withSpellbookAttributes(
                new AttributeContainer(SkillcastingAttributes.SUMMON_HEALTH, 0.25, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.MAX_MANA, 200, AttributeModifier.Operation.ADD_VALUE)
        );
    }

    @Override
    public boolean isUnique() {
        return true;
    }
}
