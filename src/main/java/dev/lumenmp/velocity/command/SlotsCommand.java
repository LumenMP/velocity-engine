package dev.lumenmp.velocity.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.VelocityEngine;
import dev.lumenmp.velocity.player.LumenPlayer;
import net.kyori.adventure.text.Component;

public final class SlotsCommand implements SimpleCommand {

    private static final TranslationKey SLOTS_KEY = TranslationKeys.COMMAND_KEY.append("slots");

    private final LumenClient client;
    private final VelocityEngine engine;

    public SlotsCommand(final LumenClient client, final VelocityEngine engine) {
        this.client = client;
        this.engine = engine;
    }

    @Override
    public void execute(final Invocation invocation) {
        if (!(invocation.source() instanceof final Player player)) {
            return;
        }

        final var args = invocation.arguments();
        final LumenPlayer lumenPlayer = LumenPlayer.player(player);
        if (args.length == 0) {
            lumenPlayer.sendMessage(SLOTS_KEY.append("current_slots"), Component.text(this.engine.slots()));
            return;
        }

        final int slots;
        try {
            slots = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            lumenPlayer.sendMessage(SLOTS_KEY.append("invalid_value"));
            return;
        }

        if (slots < 0) {
            lumenPlayer.sendMessage(SLOTS_KEY.append("invalid_value"));
            return;
        }

        lumenPlayer.sendMessage(
                SLOTS_KEY.append("success"), Component.text(this.engine.slots()), Component.text(slots));
        this.engine.slots(slots);
    }

    @Override
    public boolean hasPermission(final Invocation invocation) {
        if (!(invocation.source() instanceof final Player player)) {
            return true;
        }

        return this.client.rankService().findActiveRanksByOwner(player.getUniqueId()).stream()
                .anyMatch(rank -> this.client
                        .rankTypeService()
                        .findRankTypeById(rank.rankType())
                        .orElseThrow()
                        .weight()
                        > 200);
    }
}
