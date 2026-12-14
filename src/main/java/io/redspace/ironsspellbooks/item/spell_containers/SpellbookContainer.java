package io.redspace.ironsspellbooks.item.spell_containers;

import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import net.minecraft.world.item.ItemStack;

public class SpellbookContainer {

    public static boolean has(ItemStack stack) {
        Utils.resolveLegacySpellContainer(stack);
        return stack.has(ComponentRegistry.SPELLBOOK_CONTAINER);
    }

    public static SpellbookSkillContainer get(ItemStack stack) {
        Utils.resolveLegacySpellContainer(stack);
        return stack.get(ComponentRegistry.SPELLBOOK_CONTAINER);
    }

    public static void set(ItemStack stack, SpellbookSkillContainer container) {
        stack.set(ComponentRegistry.SPELLBOOK_CONTAINER, container);
    }
}
