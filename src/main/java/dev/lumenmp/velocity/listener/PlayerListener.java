package dev.lumenmp.velocity.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.profile.ProfileService;
import dev.lumenmp.velocity.maintenance.MaintenanceService;
import dev.lumenmp.velocity.maintenance.MaintenanceState;
import dev.lumenmp.velocity.player.LumenPlayer;
import net.kyori.adventure.text.Component;

import java.util.UUID;

import static com.velocitypowered.api.event.connection.PreLoginEvent.PreLoginComponentResult.denied;
import static dev.lumenmp.velocity.TranslationKeys.BASE_KEY;
import static net.kyori.adventure.text.Component.translatable;
import static net.kyori.adventure.translation.GlobalTranslator.render;

public final class PlayerListener {

    private final LumenClient client;
    private final MaintenanceService maintenanceService;

    public PlayerListener(final LumenClient client, final MaintenanceService maintenanceService) {
        this.client = client;
        this.maintenanceService = maintenanceService;
    }

    @Subscribe
    public void onPreLogin(final PreLoginEvent event) {
        final UUID uniqueId = event.getUniqueId();
        if (uniqueId == null) {
            event.setResult(denied(Component.text("Invalid Unique ID")));
            return;
        }

        final String username = event.getUsername();
        final ProfileService profileService = this.client.profileService();
        final Profile profile =
                profileService.findProfileById(uniqueId).orElseGet(() -> profileService.createRequest(uniqueId, username));

        boolean allowed = true;
        final MaintenanceState state = this.maintenanceService.state();
        if (state == MaintenanceState.STAFF_ONLY || state == MaintenanceState.WHITELISTED) {
            allowed = false;
            for (final String allowedRank : this.maintenanceService.allowedRanks()) {
                if (this.client.rankService().findActiveRanksByOwner(uniqueId).stream()
                        .anyMatch(rank -> rank.rankType().equalsIgnoreCase(allowedRank))) {
                    allowed = true;
                    break;
                }
            }
        }

        if (state == MaintenanceState.WHITELISTED) {
            if (this.maintenanceService.allowedPlayers().contains(uniqueId)) {
                allowed = true;
            }
        }

        if (!allowed) {
            event.setResult(denied(render(
                    translatable(
                            BASE_KEY.append("disconnect").append("maintenance").key()),
                    profile.locale())));
        }
    }

    @Subscribe
    public void onServerPostConnect(final ServerPostConnectEvent event) {
        if (event.getPreviousServer() != null) {
            return;
        }

        final LumenPlayer lumenPlayer = LumenPlayer.player(event.getPlayer());
        lumenPlayer.sendMessage(BASE_KEY.append("welcome_message"));
    }
}
