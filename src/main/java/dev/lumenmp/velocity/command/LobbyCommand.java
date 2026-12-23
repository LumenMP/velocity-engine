package dev.lumenmp.velocity.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.player.LumenPlayer;
import dev.lumenmp.velocity.server.ServerRegistry;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public final class LobbyCommand implements SimpleCommand {

    private static final TranslationKey LOBBY_KEY = TranslationKeys.COMMAND_KEY.append("hub");

    private final ServerRegistry serverRegistry;

    public LobbyCommand(final ServerRegistry serverRegistry) {
        this.serverRegistry = serverRegistry;
    }

    @Override
    public void execute(final Invocation invocation) {
        if (!(invocation.source() instanceof final Player player)) {
            return;
        }

        final Optional<ServerConnection> optionalServerConnection = player.getCurrentServer();
        if (optionalServerConnection.isEmpty()) {
            return;
        }

        final ServerConnection connection = optionalServerConnection.get();
        final LumenPlayer lumenPlayer = LumenPlayer.player(player);
        if (connection.getServerInfo().getName().toLowerCase(Locale.ROOT).contains("lobby")) {
            lumenPlayer.sendMessage(LOBBY_KEY.append("already_on_a_lobby_server"));
            return;
        }

        this.serverRegistry
                .findLobby(Set.of())
                .ifPresentOrElse(
                        registeredServer ->
                                player.createConnectionRequest(registeredServer).fireAndForget(),
                        () -> lumenPlayer.sendMessage(LOBBY_KEY.append("no_lobby_available")));
    }
}
