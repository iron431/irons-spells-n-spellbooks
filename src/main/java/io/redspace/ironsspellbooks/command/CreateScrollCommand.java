package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.redspace.ironsspellbooks.item.spell_containers.ScrollContainer;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.Collection;

public class CreateScrollCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        var level = Commands.argument("level", IntegerArgumentType.integer(1));
        var spell = Commands.argument("spell", SpellArgument.spellArgument())
                .then(IronsSpellbooksCommand.withPlayers(level, (context, players) ->
                        createScroll(context.getSource(), players, SpellArgument.getSpell(context, "spell"), IntegerArgumentType.getInteger(context, "level"))));
        return Commands.literal("scroll")
                .then(IronsSpellbooksCommand.withPlayers(spell, (context, players) ->
                        createScroll(context.getSource(), players, SpellArgument.getSpell(context, "spell"), 1)));
    }

    private static int createScroll(CommandSourceStack source, Collection<ServerPlayer> players, AbstractSpell spell, int spellLevel) throws CommandSyntaxException {
        IronsSpellbooksCommand.checkSpellLevel(spell, spellLevel);
        for (ServerPlayer player : players) {
            ItemStack scroll = new ItemStack(ItemRegistry.SCROLL.get());
            ScrollContainer.set(scroll, spell, spellLevel);
            ItemHandlerHelper.giveItemToPlayer(player, scroll);
        }
        source.sendSuccess(() -> Component.translatable("commands.irons_spellbooks.create_scroll.success", spell.getDisplayName(null), spellLevel, IronsSpellbooksCommand.describe(players)), true);
        return players.size();
    }
}
