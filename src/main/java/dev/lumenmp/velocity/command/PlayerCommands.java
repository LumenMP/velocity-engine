package dev.lumenmp.velocity.command;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.player.LumenPlayer;
import dev.lumenmp.velocity.server.ServerRegistry;
import revxrsal.commands.annotation.Command;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public final class PlayerCommands {

    private static final TranslationKey HELP_KEY = TranslationKeys.COMMAND_KEY.append("help");
    private static final TranslationKey LOBBY_KEY = TranslationKeys.COMMAND_KEY.append("hub");

    private final ServerRegistry serverRegistry;

    public PlayerCommands(final ServerRegistry serverRegistry) {
        this.serverRegistry = serverRegistry;
    }

    @Command("help")
    public void help(final LumenPlayer player) {
        player.sendMessage(HELP_KEY);
    }

    @Command({"hub", "lobby"})
    public void lobby(final LumenPlayer sender) {
        final Player player = sender.player();
        final Optional<ServerConnection> optionalServerConnection = player.getCurrentServer();
        if (optionalServerConnection.isEmpty()) {
            return;
        }

        final ServerConnection connection = optionalServerConnection.get();
        if (connection.getServerInfo().getName().toLowerCase(Locale.ROOT).contains("lobby")) {
            sender.sendMessage(LOBBY_KEY.append("already_on_a_lobby_server"));
            return;
        }

        this.serverRegistry
                .findLobby(Set.of())
                .ifPresentOrElse(
                        registeredServer ->
                                player.createConnectionRequest(registeredServer).fireAndForget(),
                        () -> sender.sendMessage(LOBBY_KEY.append("no_lobby_available")));
    }
}
