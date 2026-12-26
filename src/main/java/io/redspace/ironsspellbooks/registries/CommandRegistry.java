package io.redspace.ironsspellbooks.registries;

import io.redspace.ironsspellbooks.command.IronsSpellbooksCommand;
import io.redspace.ironsspellbooks.command.ManaCommand;
import io.redspace.ironsspellbooks.command.OpenMenuCommand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber()
public class CommandRegistry {
    @SubscribeEvent
    public static void onCommandsRegister(RegisterCommandsEvent event) {
        var dispatcher = event.getDispatcher();
        IronsSpellbooksCommand.register(dispatcher, event.getBuildContext());
        ManaCommand.register(dispatcher);
        if (!FMLLoader.isProduction()) {
            dispatcher.register(OpenMenuCommand.inscriptionTable());
            dispatcher.register(OpenMenuCommand.scrollForge());
        }
    }
}