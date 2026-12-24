package dev.lumenmp.velocity.command;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.player.LumenPlayer;
import dev.lumenmp.velocity.server.ServerRegistry;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.translation.Argument;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Default;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static net.kyori.adventure.text.Component.text;

public final class PlayerCommands {

    private static final TranslationKey HELP_KEY = TranslationKeys.COMMAND_KEY.append("help");
    private static final TranslationKey LOBBY_KEY = TranslationKeys.COMMAND_KEY.append("hub");
    private static final TranslationKey LATENCY_KEY = TranslationKeys.COMMAND_KEY.append("latency");

    private final ServerRegistry serverRegistry;

    public PlayerCommands(final ServerRegistry serverRegistry) {
        this.serverRegistry = serverRegistry;
    }

    @Command({"help", "aide", "?"})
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

    @Command({"latency", "ping", "ms"})
    public void latency(final LumenPlayer player, final @Default("me") Player target) {
        final boolean self = player.player().getUniqueId().equals(target.getUniqueId());
        final long ping = target.getPing();
        player.sendMessage(
                LATENCY_KEY.append(self ? "self" : "other"),
                text(ping),
                text(target.getUsername()),
                Argument.tag("ping_color", Tag.styling(this.pingBasedColor(ping))));
    }

    private TextColor pingBasedColor(final long ping) {
        if (ping < 25) {
            return NamedTextColor.AQUA;
        } else if (ping < 50) {
            return NamedTextColor.YELLOW;
        } else if (ping < 100) {
            return NamedTextColor.GOLD;
        } else {
            return NamedTextColor.RED;
        }
    }
}
