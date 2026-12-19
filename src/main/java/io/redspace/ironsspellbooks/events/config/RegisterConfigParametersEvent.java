package io.redspace.ironsspellbooks.events.config;

import io.redspace.ironsspellbooks.config.spell_config.SpellConfigParameter;
import net.neoforged.bus.api.Event;

import java.util.function.Consumer;

public class RegisterConfigParametersEvent extends Event {
    private final Consumer<SpellConfigParameter<?>> registrar;

    public RegisterConfigParametersEvent(Consumer<SpellConfigParameter<?>> registrar) {
        this.registrar = registrar;
    }

    public void register(SpellConfigParameter<?> parameterType) {
        this.registrar.accept(parameterType);
    }
}
