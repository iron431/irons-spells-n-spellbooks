package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.redspace.ironsspellbooks.data.LearnedSpellData;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.DataAttachmentRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.function.Predicate;

public class LearnSpellCommand {
    private static final SimpleCommandExceptionType ERROR_NOTHING_LEARNED = new SimpleCommandExceptionType(Component.translatable("commands.irons_spellbooks.learn_spell.failed"));
    private static final SimpleCommandExceptionType ERROR_NOTHING_REMOVED = new SimpleCommandExceptionType(Component.translatable("commands.irons_spellbooks.learn_spell.remove.failed"));

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("learn_spell")
                .then(IronsSpellbooksCommand.withPlayers(Commands.literal("all"), (context, players) -> learnAll(context.getSource(), players)))
                .then(IronsSpellbooksCommand.withPlayers(Commands.literal("remove_all"), (context, players) -> removeAll(context.getSource(), players)))
                .then(Commands.literal("remove")
                        .then(IronsSpellbooksCommand.withPlayers(Commands.argument("spell", SpellArgument.spellArgument()),
                                (context, players) -> remove(context.getSource(), players, SpellArgument.getSpell(context, "spell")))))
                .then(IronsSpellbooksCommand.withPlayers(Commands.argument("spell", SpellArgument.spellArgument()),
                        (context, players) -> learn(context.getSource(), players, SpellArgument.getSpell(context, "spell"))));
    }

    private static int learn(CommandSourceStack source, Collection<ServerPlayer> players, AbstractSpell spell) throws CommandSyntaxException {
        int changed = changeLearnedSpells(players, learned -> learned.learnedSpells.add(spell.getSkillId()));
        if (changed == 0) {
            throw ERROR_NOTHING_LEARNED.create();
        }
        source.sendSuccess(() -> Component.translatable("commands.irons_spellbooks.learn_spell.success", spell.getDisplayName(null), IronsSpellbooksCommand.describe(players)), true);
        return changed;
    }

    private static int learnAll(CommandSourceStack source, Collection<ServerPlayer> players) throws CommandSyntaxException {
        var spells = SpellRegistry.getEnabledSpells().stream().filter(AbstractSpell::requiresLearning).map(AbstractSpell::getSkillId).toList();
        int changed = changeLearnedSpells(players, learned -> learned.learnedSpells.addAll(spells));
        if (changed == 0) {
            throw ERROR_NOTHING_LEARNED.create();
        }
        source.sendSuccess(() -> Component.translatable("commands.irons_spellbooks.learn_spell.all.success", IronsSpellbooksCommand.describe(players)), true);
        return changed;
    }

    private static int remove(CommandSourceStack source, Collection<ServerPlayer> players, AbstractSpell spell) throws CommandSyntaxException {
        int changed = changeLearnedSpells(players, learned -> learned.learnedSpells.remove(spell.getSkillId()));
        if (changed == 0) {
            throw ERROR_NOTHING_REMOVED.create();
        }
        source.sendSuccess(() -> Component.translatable("commands.irons_spellbooks.learn_spell.remove.success", spell.getDisplayName(null), IronsSpellbooksCommand.describe(players)), true);
        return changed;
    }

    private static int removeAll(CommandSourceStack source, Collection<ServerPlayer> players) throws CommandSyntaxException {
        int changed = changeLearnedSpells(players, learned -> {
            boolean hadSpells = !learned.learnedSpells.isEmpty();
            learned.clear();
            return hadSpells;
        });
        if (changed == 0) {
            throw ERROR_NOTHING_REMOVED.create();
        }
        source.sendSuccess(() -> Component.translatable("commands.irons_spellbooks.learn_spell.remove_all.success", IronsSpellbooksCommand.describe(players)), true);
        return changed;
    }

    private static int changeLearnedSpells(Collection<ServerPlayer> players, Predicate<LearnedSpellData> change) {
        int changed = 0;
        for (ServerPlayer player : players) {
            if (change.test(MagicData.get(player).getLearnedSpellData())) {
                player.syncData(DataAttachmentRegistry.MAGIC_DATA);
                changed++;
            }
        }
        return changed;
    }
}
