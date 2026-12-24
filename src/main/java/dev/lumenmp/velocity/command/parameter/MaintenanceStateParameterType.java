package dev.lumenmp.velocity.command.parameter;

import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.command.exception.TranslatableCommandException;
import dev.lumenmp.velocity.maintenance.MaintenanceState;
import org.jspecify.annotations.NonNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.node.ExecutionContext;
import revxrsal.commands.parameter.ParameterType;
import revxrsal.commands.stream.MutableStringStream;
import revxrsal.commands.velocity.actor.VelocityCommandActor;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static net.kyori.adventure.text.Component.text;

public final class MaintenanceStateParameterType implements ParameterType<VelocityCommandActor, MaintenanceState> {

    private static final List<String> NAMES = Arrays.stream(MaintenanceState.values())
            .map(state -> state.name().toLowerCase(Locale.ROOT))
            .toList();

    @Override
    public MaintenanceState parse(
            final @NonNull MutableStringStream input, final @NonNull ExecutionContext<VelocityCommandActor> context) {
        final String name = input.readString();
        try {
            return MaintenanceState.valueOf(name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new TranslatableCommandException(
                    TranslationKeys.COMMAND_KEY
                            .append("maintenance")
                            .append("state")
                            .append("invalid_state"),
                    text(name));
        }
    }

    @Override
    public @NonNull SuggestionProvider<VelocityCommandActor> defaultSuggestions() {
        return SuggestionProvider.of(NAMES);
    }
}
