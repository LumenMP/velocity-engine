package dev.lumenmp.velocity.command.parameter;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.command.exception.TranslatableCommandException;
import org.jspecify.annotations.NonNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.node.ExecutionContext;
import revxrsal.commands.parameter.ParameterType;
import revxrsal.commands.stream.MutableStringStream;
import revxrsal.commands.velocity.actor.VelocityCommandActor;

import static net.kyori.adventure.text.Component.text;

public final class ProfileParameterType implements ParameterType<VelocityCommandActor, Profile> {

    private final ProxyServer server;
    private final LumenClient client;

    public ProfileParameterType(final ProxyServer server, final LumenClient client) {
        this.server = server;
        this.client = client;
    }

    @Override
    public Profile parse(
            final @NonNull MutableStringStream input, final @NonNull ExecutionContext<VelocityCommandActor> context) {
        final String name = input.readString();
        return this.client
                .profileService()
                .findProfileByName(name)
                .orElseThrow(() -> new TranslatableCommandException(
                        TranslationKeys.commandKey(context.command()).append("invalid_profile"), text(name)));
    }

    @Override
    public @NonNull SuggestionProvider<VelocityCommandActor> defaultSuggestions() {
        return context ->
                this.server.getAllPlayers().stream().map(Player::getUsername).toList();
    }
}
