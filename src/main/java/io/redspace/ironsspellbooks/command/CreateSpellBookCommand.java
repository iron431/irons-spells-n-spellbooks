package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookContainer;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookSkillContainer;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.skillcasting.data.skill.SkillData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.Collection;

public class CreateSpellBookCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        var slots = Commands.argument("slots", IntegerArgumentType.integer(1, 20))
                .then(IronsSpellbooksCommand.withPlayers(Commands.literal("random"), (context, players) ->
                        createSpellBook(context.getSource(), players, IntegerArgumentType.getInteger(context, "slots"), true)));
        return Commands.literal("spell_book")
                .then(IronsSpellbooksCommand.withPlayers(slots, (context, players) ->
                        createSpellBook(context.getSource(), players, IntegerArgumentType.getInteger(context, "slots"), false)));
    }

    private static int createSpellBook(CommandSourceStack source, Collection<ServerPlayer> players, int slots, boolean randomSpells) {
        for (ServerPlayer player : players) {
            var spellContainer = SpellbookSkillContainer.create(slots).mutableCopy();
            if (randomSpells) {
                RandomSource random = source.getLevel().random;
                for (int i = 0; i < slots; i++) {
                    AbstractSpell spell = new SpellFilter().getRandomSpell(random, candidate ->
                            candidate.isEnabled() && candidate.allowLooting() && spellContainer.getIndexForSkill(candidate) == -1);
                    if (spell == null) {
                        break;
                    }
                    spellContainer.addSkill(new SkillData(spell, random.nextIntBetweenInclusive(1, spell.getMaxLevel())));
                }
            }
            ItemStack spellBook = new ItemStack(ItemRegistry.WIMPY_SPELL_BOOK.get());
            SpellbookContainer.set(spellBook, spellContainer.toImmutable());
            ItemHandlerHelper.giveItemToPlayer(player, spellBook);
        }
        source.sendSuccess(() -> Component.translatable("commands.irons_spellbooks.create_spell_book.success", slots, IronsSpellbooksCommand.describe(players)), true);
        return players.size();
    }
}
