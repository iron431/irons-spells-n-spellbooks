package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.resources.Identifier;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SpellArgument implements ArgumentType<String> {
    private static final List<String> EXAMPLES = Arrays.asList("angel_wings", "electrocute", "spell_addon_mod:spell_name");

    public static SpellArgument spellArgument() {
        return new SpellArgument();
    }

    @Override
    public String parse(final StringReader reader) throws CommandSyntaxException {
        int i = reader.getCursor();

        while (reader.canRead() && Identifier.isAllowedInIdentifier(reader.peek())) {
            reader.skip();
        }

        return reader.getString().substring(i, reader.getCursor());
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        var registeredSpells = SpellRegistry.REGISTRY.entrySet().stream().map(entry -> {
            if (entry.getKey().identifier().getNamespace().equals(IronsSpellbooks.MODID)) {
                return entry.getKey().identifier().getPath();
            } else {
                return entry.getKey().identifier().toString();
            }
        }).sorted((String s1, String s2) -> {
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