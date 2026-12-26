package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.skillcasting.registry.SkillcastingRegistries;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SpellArgument implements ArgumentType<AbstractSpell> {
    private static final List<String> EXAMPLES = Arrays.asList("angel_wings", "electrocute", "spell_addon_mod:spell_name");

    private static final DynamicCommandExceptionType ERROR_UNKNOWN_SPELL = new DynamicCommandExceptionType(id -> Component.translatableEscape("commands.irons_spellbooks.generic.unknown_spell", id));

    public static SpellArgument spellArgument() {
        return new SpellArgument();
    }

    public static AbstractSpell getSpell(CommandContext<?> context, String name) {
        return context.getArgument(name, AbstractSpell.class);
    }

    @Override
    public AbstractSpell parse(final StringReader reader) throws CommandSyntaxException {
        int i = reader.getCursor();

        while (reader.canRead() && ResourceLocation.isAllowedInResourceLocation(reader.peek())) {
            reader.skip();
        }

        String id = reader.getString().substring(i, reader.getCursor());
        ResourceLocation spellId = id.contains(":") ? ResourceLocation.tryParse(id) : IronsSpellbooks.id(id);
        AbstractSpell spell = spellId == null ? null : SpellRegistry.getSpell(spellId);
        if (spell == null) {
            reader.setCursor(i);
            throw ERROR_UNKNOWN_SPELL.createWithContext(reader, id);
        }
        return spell;
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        var registeredSpells = SkillcastingRegistries.SKILL_REGISTRY.holders().filter(h -> h.value() instanceof AbstractSpell).map(entry -> {
            if (entry.getKey().location().getNamespace().equals(IronsSpellbooks.MODID)) {
                return entry.getKey().location().getPath();
            } else {
                return entry.getKey().location().toString();
            }
        }).sorted((s1, s2) -> {
            if (s1.contains(":") && s2.contains(":")) {
                return s1.compareTo(s2);
            } else if (s1.contains(":")) {
                return 1;
            } else if (s2.contains(":")) {
                return -1;
            } else {
                return s1.compareTo(s2);
            }
        }).toList();

        return SharedSuggestionProvider.suggest(registeredSpells, builder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}