package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.redspace.skillcasting.data.SkillcastingData;
import io.redspace.skillcasting.data.cast.CasterRef;
import io.redspace.skillcasting.network.SkillcastingNetwork;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public class ClearCooldownCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("cooldowns")
                .then(IronsSpellbooksCommand.withPlayers(Commands.literal("clear"), (context, players) -> clearCooldowns(context.getSource(), players)));
    }

    private static int clearCooldowns(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            SkillcastingData skillcastingData = SkillcastingData.get(player);
            skillcastingData.cooldowns().clear();
            SkillcastingNetwork.syncAllCooldowns(CasterRef.entity(player), skillcastingData);
        }
        source.sendSuccess(() -> Component.translatable("commands.irons_spellbooks.cooldowns.clear.success", IronsSpellbooksCommand.describe(players)), true);
        return players.size();
    }
}
