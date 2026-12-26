package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.redspace.ironsspellbooks.entity.mobs.debug_wizard.DebugWizard;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class CreateDebugWizardCommand {
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.irons_spellbooks.create_debug_wizard.failed"));

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("wizard")
                .then(Commands.argument("spell", SpellArgument.spellArgument())
                        .executes(context -> createDebugWizard(context.getSource(), SpellArgument.getSpell(context, "spell"), 1, false, 0))
                        .then(Commands.argument("level", IntegerArgumentType.integer(1))
                                .executes(context -> createDebugWizard(context.getSource(), SpellArgument.getSpell(context, "spell"), IntegerArgumentType.getInteger(context, "level"), false, 0))
                                .then(Commands.argument("targets_player", BoolArgumentType.bool())
                                        .executes(context -> createDebugWizard(context.getSource(), SpellArgument.getSpell(context, "spell"), IntegerArgumentType.getInteger(context, "level"), BoolArgumentType.getBool(context, "targets_player"), 0))
                                        .then(Commands.argument("cancel_after_ticks", IntegerArgumentType.integer(0))
                                                .executes(context -> createDebugWizard(context.getSource(), SpellArgument.getSpell(context, "spell"), IntegerArgumentType.getInteger(context, "level"), BoolArgumentType.getBool(context, "targets_player"), IntegerArgumentType.getInteger(context, "cancel_after_ticks")))))));
    }

    private static int createDebugWizard(CommandSourceStack source, AbstractSpell spell, int spellLevel, boolean targetsPlayer, int cancelAfterTicks) throws CommandSyntaxException {
        IronsSpellbooksCommand.checkSpellLevel(spell, spellLevel);
        var debugWizard = new DebugWizard(EntityRegistry.DEBUG_WIZARD.get(), source.getLevel(), spell, spellLevel, targetsPlayer, cancelAfterTicks);
        debugWizard.setPos(source.getPosition());
        if (!source.getLevel().addFreshEntity(debugWizard)) {
            throw ERROR_FAILED.create();
        }
        return 1;
    }
}
