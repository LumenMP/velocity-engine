package dev.lumenmp.velocity.command;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.command.annotation.RequiredWeight;
import dev.lumenmp.velocity.maintenance.MaintenanceService;
import dev.lumenmp.velocity.maintenance.MaintenanceState;
import dev.lumenmp.velocity.player.LumenPlayer;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.CommandPlaceholder;
import revxrsal.commands.annotation.Subcommand;

import java.util.Locale;
import java.util.UUID;

import static dev.kurai.i18n4j.TranslationKey.translationKey;
import static net.kyori.adventure.text.Component.text;

@Command("maintenance")
@RequiredWeight(201)
public final class MaintenanceCommand {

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

    @CommandPlaceholder
    public void root(final LumenPlayer sender) {
        this.help(sender);
    }

    @Subcommand({"help", "set", "rank", "rank allow", "rank deny", "player", "player allow", "player deny"})
    public void help(final LumenPlayer sender) {
        sender.sendMessage(MAINTENANCE_KEY.append("header"));
        sender.sendMessage(MAINTENANCE_KEY.append("help"));
        sender.sendMessage(MAINTENANCE_KEY.append("footer"));
    }

    @Subcommand("info")
    public void info(final LumenPlayer sender) {
        sender.sendMessage(MAINTENANCE_KEY.append("header"));
        sender.sendMessage(
                MAINTENANCE_KEY.append("info"),
                text(this.maintenanceService.state().name().toLowerCase(Locale.ROOT)),
                text(this.maintenanceService.allowedRanks().size()),
                text(this.maintenanceService.allowedPlayers().size()));
        sender.sendMessage(MAINTENANCE_KEY.append("footer"));
    }

    @Subcommand("set")
    public void set(final LumenPlayer sender, final MaintenanceState state) {
        this.maintenanceService.state(state);
        sender.sendMessage(STATE_KEY.append("success"), text(state.name().toLowerCase(Locale.ROOT)));
    }

    @Subcommand("rank allow")
    public void allowRank(final LumenPlayer sender, final RankType rank) {
        final boolean added = this.maintenanceService.allowRank(rank.id());
        sender.sendMessage(
                RANK_KEY.append("allow").append(added ? "success" : "already_authorized"), text(rank.id()));
    }

    @Subcommand("rank deny")
    public void denyRank(final LumenPlayer sender, final RankType rank) {
        final boolean removed = this.maintenanceService.denyRank(rank.id());
        sender.sendMessage(
                RANK_KEY.append("deny").append(removed ? "success" : "already_unauthorized"), text(rank.id()));
    }

    @Subcommand("rank list")
    public void listRanks(final LumenPlayer sender) {
        if (this.maintenanceService.allowedRanks().isEmpty()) {
            sender.sendMessage(RANK_KEY.append("list").append("empty"));
            return;
        }

        sender.sendMessage(RANK_KEY.append("list"));
        for (final String rankType : this.maintenanceService.allowedRanks()) {
            sender.sendMessage(
                    RANK_KEY.append("list").append("entry"),
                    sender.render(translationKey("rank." + rankType + ".display")));
        }
    }

    @Subcommand("player allow")
    public void allowPlayer(final LumenPlayer sender, final Profile player) {
        final boolean added = this.maintenanceService.allowPlayer(player.id());
        sender.sendMessage(
                PLAYER_KEY.append("allow").append(added ? "success" : "already_authorized"), text(player.name()));
    }

    @Subcommand("player deny")
    public void denyPlayer(final LumenPlayer sender, final Profile player) {
        final boolean removed = this.maintenanceService.denyPlayer(player.id());
        sender.sendMessage(
                PLAYER_KEY.append("deny").append(removed ? "success" : "already_unauthorized"),
                text(player.name()));
    }

    @Subcommand("player list")
    public void listPlayers(final LumenPlayer sender) {
        if (this.maintenanceService.allowedPlayers().isEmpty()) {
            sender.sendMessage(PLAYER_KEY.append("list").append("empty"));
            return;
        }

        sender.sendMessage(PLAYER_KEY.append("list"));
        for (final UUID uuid : this.maintenanceService.allowedPlayers()) {
            this.client
                    .profileService()
                    .findProfileById(uuid)
                    .ifPresent(profile ->
                            sender.sendMessage(PLAYER_KEY.append("list").append("entry"), text(profile.name())));
        }
    }
}
