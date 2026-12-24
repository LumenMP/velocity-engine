package dev.lumenmp.velocity.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.maintenance.MaintenanceService;
import dev.lumenmp.velocity.maintenance.MaintenanceState;
import dev.lumenmp.velocity.player.LumenPlayer;

import java.util.Locale;
import java.util.UUID;

import static dev.kurai.i18n4j.TranslationKey.translationKey;
import static net.kyori.adventure.text.Component.text;

public final class MaintenanceCommand implements SimpleCommand {

    private static final TranslationKey MAINTENANCE_KEY = TranslationKeys.COMMAND_KEY.append("maintenance");
    private static final TranslationKey STATE_KEY = MAINTENANCE_KEY.append("state");
    private static final TranslationKey RANK_KEY = MAINTENANCE_KEY.append("rank");
    private static final TranslationKey PLAYER_KEY = MAINTENANCE_KEY.append("player");

    private final LumenClient client;
    private final MaintenanceService maintenanceService;

    public MaintenanceCommand(final LumenClient client, final MaintenanceService maintenanceService) {
        this.client = client;
        this.maintenanceService = maintenanceService;
    }

    @Override
    public void execute(final Invocation invocation) {
        if (!(invocation.source() instanceof final Player player)) {
            return;
        }

        final var args = invocation.arguments();
        final LumenPlayer lumenPlayer = LumenPlayer.player(player);
        if (args.length < 1 || args[0].equalsIgnoreCase("help")) {
            this.sendHelp(lumenPlayer);
            return;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "info" -> {
                lumenPlayer.sendMessage(MAINTENANCE_KEY.append("header"));
                lumenPlayer.sendMessage(
                        MAINTENANCE_KEY.append("info"),
                        text(this.maintenanceService.state().name().toLowerCase(Locale.ROOT)),
                        text(this.maintenanceService.allowedRanks().size()),
                        text(this.maintenanceService.allowedPlayers().size()));
                lumenPlayer.sendMessage(MAINTENANCE_KEY.append("footer"));
            }

            case "set" -> {
                if (args.length < 2) {
                    this.sendHelp(lumenPlayer);
                    return;
                }

                final MaintenanceState state;
                try {
                    state = MaintenanceState.valueOf(args[1].toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    lumenPlayer.sendMessage(STATE_KEY.append("invalid_state"), text(args[1]));
                    return;
                }

                this.maintenanceService.state(state);
                lumenPlayer.sendMessage(
                        STATE_KEY.append("success"), text(state.name().toLowerCase(Locale.ROOT)));
            }

            case "rank" -> {
                if (args.length < 2) {
                    this.sendHelp(lumenPlayer);
                    return;
                }

                switch (args[1].toLowerCase(Locale.ROOT)) {
                    case "allow" ->
                        this.client
                                .rankTypeService()
                                .findRankTypeById(args[2])
                                .ifPresentOrElse(
                                        rankType -> {
                                            if (this.maintenanceService.allowRank(rankType.id())) {
                                                lumenPlayer.sendMessage(
                                                        RANK_KEY.append("allow").append("success"),
                                                        text(rankType.id()));
                                            } else {
                                                lumenPlayer.sendMessage(
                                                        RANK_KEY.append("allow").append("already_authorized"),
                                                        text(rankType.id()));
                                            }
                                        },
                                        () -> lumenPlayer.sendMessage(
                                                RANK_KEY.append("allow").append("invalid_rank"), text(args[2])));
                    case "deny" ->
                        this.client
                                .rankTypeService()
                                .findRankTypeById(args[2])
                                .ifPresentOrElse(
                                        rankType -> {
                                            if (this.maintenanceService.denyRank(rankType.id())) {
                                                lumenPlayer.sendMessage(
                                                        RANK_KEY.append("deny").append("success"), text(rankType.id()));
                                            } else {
                                                lumenPlayer.sendMessage(
                                                        RANK_KEY.append("deny").append("already_unauthorized"),
                                                        text(rankType.id()));
                                            }
                                        },
                                        () -> lumenPlayer.sendMessage(
                                                RANK_KEY.append("deny").append("invalid_rank"), text(args[2])));
                    case "list" -> {
                        if (this.maintenanceService.allowedRanks().isEmpty()) {
                            lumenPlayer.sendMessage(RANK_KEY.append("list").append("empty"));
                            return;
                        }

                        lumenPlayer.sendMessage(RANK_KEY.append("list"));
                        for (final String rankType : this.maintenanceService.allowedRanks()) {
                            lumenPlayer.sendMessage(
                                    RANK_KEY.append("list").append("entry"),
                                    lumenPlayer.render(translationKey("rank." + rankType + ".display")));
                        }
                    }
                }
            }

            case "player" -> {
                if (args.length < 2) {
                    this.sendHelp(lumenPlayer);
                    return;
                }

                switch (args[1].toLowerCase(Locale.ROOT)) {
                    case "allow" ->
                        this.client
                                .profileService()
                                .findProfileByName(args[2])
                                .ifPresentOrElse(
                                        profile -> {
                                            if (this.maintenanceService.allowPlayer(profile.id())) {
                                                lumenPlayer.sendMessage(
                                                        PLAYER_KEY
                                                                .append("allow")
                                                                .append("success"),
                                                        text(profile.name()));
                                            } else {
                                                lumenPlayer.sendMessage(
                                                        PLAYER_KEY
                                                                .append("allow")
                                                                .append("already_authorized"),
                                                        text(profile.name()));
                                            }
                                        },
                                        () -> lumenPlayer.sendMessage(
                                                PLAYER_KEY.append("allow").append("invalid_profile"), text(args[2])));
                    case "deny" ->
                        this.client
                                .profileService()
                                .findProfileByName(args[2])
                                .ifPresentOrElse(
                                        profile -> {
                                            if (this.maintenanceService.denyPlayer(profile.id())) {
                                                lumenPlayer.sendMessage(
                                                        PLAYER_KEY
                                                                .append("deny")
                                                                .append("success"),
                                                        text(profile.name()));
                                            } else {
                                                lumenPlayer.sendMessage(
                                                        PLAYER_KEY
                                                                .append("deny")
                                                                .append("already_unauthorized"),
                                                        text(profile.name()));
                                            }
                                        },
                                        () -> lumenPlayer.sendMessage(
                                                PLAYER_KEY.append("deny").append("invalid_profile"), text(args[2])));
                    case "list" -> {
                        if (this.maintenanceService.allowedPlayers().isEmpty()) {
                            lumenPlayer.sendMessage(PLAYER_KEY.append("list").append("empty"));
                            return;
                        }

                        lumenPlayer.sendMessage(PLAYER_KEY.append("list"));
                        for (final UUID uuid : this.maintenanceService.allowedPlayers()) {
                            this.client
                                    .profileService()
                                    .findProfileById(uuid)
                                    .ifPresent(profile -> lumenPlayer.sendMessage(
                                            PLAYER_KEY.append("list").append("entry"), text(profile.name())));
                        }
                    }
                }
            }
        }
    }

    private void sendHelp(final LumenPlayer player) {
        player.sendMessage(MAINTENANCE_KEY.append("header"));
        player.sendMessage(MAINTENANCE_KEY.append("help"));
        player.sendMessage(MAINTENANCE_KEY.append("footer"));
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
