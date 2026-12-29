package dev.lumenmp.velocity.command;

import com.google.common.collect.Maps;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.link.DiscordLinkCode;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.VelocityEngine;
import dev.lumenmp.velocity.player.LumenPlayer;
import dev.lumenmp.velocity.server.ServerRegistry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.translation.Argument;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Default;

import java.util.*;

import static net.kyori.adventure.text.Component.text;

public final class PlayerCommands {

    private static final TranslationKey HELP_KEY = TranslationKeys.COMMAND_KEY.append("help");
    private static final TranslationKey LOBBY_KEY = TranslationKeys.COMMAND_KEY.append("hub");
    private static final TranslationKey LATENCY_KEY = TranslationKeys.COMMAND_KEY.append("latency");
    private static final TranslationKey PRIVATE_MESSAGE_KEY = TranslationKeys.COMMAND_KEY.append("private_message");
    private static final TranslationKey REPLY_KEY = TranslationKeys.COMMAND_KEY.append("reply");
    private static final TranslationKey UNLINK_KEY = TranslationKeys.COMMAND_KEY.append("unlink");
    private static final TranslationKey LINK_KEY = TranslationKeys.COMMAND_KEY.append("link");

    private final VelocityEngine engine;
    private final LumenClient client;
    private final ServerRegistry serverRegistry;

    private final Map<UUID, UUID> lastMessageReceived;

    public PlayerCommands(final VelocityEngine engine, final LumenClient client, final ServerRegistry serverRegistry) {
        this.engine = engine;
        this.client = client;
        this.serverRegistry = serverRegistry;
        this.lastMessageReceived = Maps.newHashMap();
    }

    @Command("unlink")
    public void unlink(final LumenPlayer player) {
        this.client
                .profileService()
                .findProfileById(player.player().getUniqueId())
                .ifPresent(profile -> profile.discordId()
                        .ifPresentOrElse(
                                _ -> {
                                    this.client.discordLinkService().unlink(profile.id());
                                    player.sendMessage(UNLINK_KEY.append("success"));
                                },
                                () -> player.sendMessage(UNLINK_KEY.append("not_linked"))));
    }

    @Command("link")
    public void link(final LumenPlayer player) {
        this.client
                .profileService()
                .findProfileById(player.player().getUniqueId())
                .ifPresent(profile -> profile.discordId()
                        .ifPresentOrElse(_ -> player.sendMessage(LINK_KEY.append("already_linked")), () -> {
                            final DiscordLinkCode code = this.client
                                    .discordLinkService()
                                    .createLinkCode(player.player().getUniqueId());
                            player.sendMessage(LINK_KEY.append("link"), text(code.code()));
                        }));
    }

    @Command({"tell", "msg", "mp"})
    public void tell(final LumenPlayer player, final Player receiver, final Component message) {
        if (player.player().getUniqueId().equals(receiver.getUniqueId())) {
            player.sendMessage(PRIVATE_MESSAGE_KEY.append("cannot_message_self"));
            return;
        }

        this.sendMessage(player, LumenPlayer.player(receiver), message);
    }

    @Command({"reply", "r"})
    public void reply(final LumenPlayer player, final Component message) {
        final UUID uuid = this.lastMessageReceived.get(player.player().getUniqueId());
        if (uuid == null) {
            player.sendMessage(REPLY_KEY.append("no_message_received"));
            return;
        }

        this.engine
                .server()
                .getPlayer(uuid)
                .ifPresentOrElse(
                        receiver -> this.sendMessage(player, LumenPlayer.player(receiver), message),
                        () -> player.sendMessage(REPLY_KEY.append("offline_receiver")));
    }

    private void sendMessage(final LumenPlayer sender, final LumenPlayer receiver, final Component message) {
        this.lastMessageReceived.put(
                receiver.player().getUniqueId(), sender.player().getUniqueId());
        sender.sendMessage(
                PRIVATE_MESSAGE_KEY.append("sent"), text(receiver.player().getUsername()), message);
        receiver.sendMessage(
                PRIVATE_MESSAGE_KEY.append("received"), text(sender.player().getUsername()), message);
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
