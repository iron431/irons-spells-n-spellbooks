package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.redspace.ironsspellbooks.block.scroll_forge.ScrollForgeTile;
import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import io.redspace.ironsspellbooks.gui.inscription_table.InscriptionTableMenu;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

public class OpenMenuCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> inscriptionTable() {
        return openMenu("it", "ui.irons_spellbooks.inscription_table_title",
                (containerId, inventory, player) -> new InscriptionTableMenu(containerId, inventory, accessWithoutBlock(player)));
    }

    public static LiteralArgumentBuilder<CommandSourceStack> scrollForge() {
        return openMenu("sf", "ui.irons_spellbooks.scroll_forge_title",
                (containerId, inventory, player) -> new ScrollForgeTile(player.blockPosition(), BlockRegistry.SCROLL_FORGE_BLOCK.get().defaultBlockState())
                        .createMenu(containerId, inventory, player));
    }

    public static LiteralArgumentBuilder<CommandSourceStack> arcaneAnvil() {
        return openMenu("anvil", "ui.irons_spellbooks.arcane_anvil_title",
                (containerId, inventory, player) -> new ArcaneAnvilMenu(containerId, inventory, accessWithoutBlock(player)));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> openMenu(String name, String title, MenuConstructor menu) {
        return Commands.literal(name).executes(context -> {
            ServerPlayer player = context.getSource().getPlayerOrException();
            player.openMenu(new SimpleMenuProvider(menu, Component.translatable(title)), player.blockPosition());
            return 1;
        });
    }

    private static ContainerLevelAccess accessWithoutBlock(Player player) {
        return new ContainerLevelAccess() {
            @Override
            public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> levelPosConsumer) {
                return Optional.empty();
            }

            @Override
            public void execute(BiConsumer<Level, BlockPos> levelPosConsumer) {
                // menus return their items through execute, which does nothing on ContainerLevelAccess.NULL
                levelPosConsumer.accept(player.level(), player.blockPosition());
            }
        };
    }
}
