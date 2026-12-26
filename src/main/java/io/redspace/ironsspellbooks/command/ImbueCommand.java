package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.redspace.ironsspellbooks.item.spell_containers.ImbuedContainer;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.util.Utils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;

public class ImbueCommand {
    private static final SimpleCommandExceptionType ERROR_NO_ITEM = new SimpleCommandExceptionType(Component.translatable("commands.irons_spellbooks.imbue.failed"));

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        var level = Commands.argument("level", IntegerArgumentType.integer(1));
        var spell = Commands.argument("spell", SpellArgument.spellArgument())
                .then(IronsSpellbooksCommand.withPlayers(level, (context, players) ->
                        imbue(context.getSource(), players, SpellArgument.getSpell(context, "spell"), IntegerArgumentType.getInteger(context, "level"))));
        return Commands.literal("imbue")
                .then(IronsSpellbooksCommand.withPlayers(spell, (context, players) ->
                        imbue(context.getSource(), players, SpellArgument.getSpell(context, "spell"), 1)));
    }

    private static int imbue(CommandSourceStack source, Collection<ServerPlayer> players, AbstractSpell spell, int spellLevel) throws CommandSyntaxException {
        IronsSpellbooksCommand.checkSpellLevel(spell, spellLevel);
        List<ServerPlayer> holders = players.stream().filter(player -> Utils.canImbue(player.getMainHandItem())).toList();
        if (holders.isEmpty()) {
            throw ERROR_NO_ITEM.create();
        }
        for (ServerPlayer player : holders) {
            ImbuedContainer.applyImbue(player.getMainHandItem(), spell, spellLevel);
        }
        source.sendSuccess(() -> Component.translatable("commands.irons_spellbooks.imbue.success", spell.getDisplayName(null), spellLevel, IronsSpellbooksCommand.describe(holders)), true);
        return holders.size();
    }
}
