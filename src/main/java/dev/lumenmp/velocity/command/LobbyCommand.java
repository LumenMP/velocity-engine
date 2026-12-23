package dev.lumenmp.velocity.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import dev.lumenmp.velocity.server.ServerRegistry;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public final class LobbyCommand implements SimpleCommand {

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
        if (connection.getServerInfo().getName().toLowerCase(Locale.ROOT).contains("lobby")) {
            player.sendRichMessage("<red>Vous êtes déjà connecté à un lobby.");
            return;
        }

        this.serverRegistry
                .findLobby(Set.of())
                .ifPresentOrElse(
                        registeredServer ->
                                player.createConnectionRequest(registeredServer).fireAndForget(),
                        () -> player.sendRichMessage(
                                "<red>Aucun lobby ne peut vous accueillir pour le moment... Veuillez réessayer plus tard."));
    }
}
