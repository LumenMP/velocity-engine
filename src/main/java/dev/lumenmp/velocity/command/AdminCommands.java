package dev.lumenmp.velocity.command;

import com.velocitypowered.api.proxy.Player;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.VelocityEngine;
import dev.lumenmp.velocity.command.annotation.RequiredWeight;
import dev.lumenmp.velocity.player.LumenPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import revxrsal.commands.annotation.Command;

import static dev.kurai.i18n4j.TranslationKey.translationKey;
import static net.kyori.adventure.text.Component.text;

public final class AdminCommands {

    private static final TranslationKey BROADCAST_KEY = TranslationKeys.COMMAND_KEY.append("broadcast");

    private final VelocityEngine engine;
    private final LumenClient client;

    public AdminCommands(final VelocityEngine engine, final LumenClient client) {
        this.engine = engine;
        this.client = client;
    }

    @Command({"broadcast", "bc"})
    @RequiredWeight(200)
    public void broadcast(final LumenPlayer player, final Component message) {
        final String rankTypeId =
                this.client.rankService().findActiveRanksByOwner(player.player().getUniqueId()).stream()
                        .findFirst()
                        .orElseThrow()
                        .rankType();

        for (final Player receiver : this.engine.server().getAllPlayers()) {
            final LumenPlayer lumenPlayer = LumenPlayer.player(receiver);
            lumenPlayer.sendMessage(
                    BROADCAST_KEY,
                    lumenPlayer
                            .render(translationKey("rank.%s.display".formatted(rankTypeId)))
                            .appendSpace()
                            .append(text(player.player().getUsername()).decoration(TextDecoration.BOLD, false)),
                    message);
        }
    }
}
