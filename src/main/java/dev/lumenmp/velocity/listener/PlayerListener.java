package dev.lumenmp.velocity.listener;

import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.permission.PermissionsSetupEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.exception.LumenException;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.profile.ProfileService;
import dev.lumenmp.velocity.VelocityEngine;
import dev.lumenmp.velocity.maintenance.MaintenanceState;
import dev.lumenmp.velocity.permission.AdminPermissionProvider;
import dev.lumenmp.velocity.player.LumenPlayer;
import net.kyori.adventure.text.Component;

import java.net.InetSocketAddress;
import java.util.Optional;
import java.util.UUID;

import static com.velocitypowered.api.event.connection.PreLoginEvent.PreLoginComponentResult.denied;
import static dev.lumenmp.velocity.TranslationKeys.BASE_KEY;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;
import static net.kyori.adventure.translation.GlobalTranslator.render;

public final class PlayerListener {

    private final LumenClient client;
    private final VelocityEngine engine;

    public PlayerListener(final LumenClient client, final VelocityEngine engine) {
        this.client = client;
        this.engine = engine;
    }

    @Subscribe
    public void onPermissionsSetup(final PermissionsSetupEvent event) {
        if (event.getSubject() instanceof Player) {
            event.setProvider(new AdminPermissionProvider(this.client, this.engine.logger(), event.getProvider()));
        }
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
        final Profile profile = profileService
                .findProfileById(uniqueId)
                .orElseGet(() -> profileService.createRequest(uniqueId, username));

        boolean allowed = true;
        final MaintenanceState state = this.engine.maintenanceService().state();
        if (state == MaintenanceState.STAFF_ONLY || state == MaintenanceState.WHITELISTED) {
            allowed = false;
            for (final String allowedRank : this.engine.maintenanceService().allowedRanks()) {
                if (this.client.rankService().findActiveRanksByOwner(uniqueId).stream()
                        .anyMatch(rank -> rank.rankType().equalsIgnoreCase(allowedRank))) {
                    allowed = true;
                    break;
                }
            }
        }

        if (state == MaintenanceState.WHITELISTED) {
            if (this.engine.maintenanceService().allowedPlayers().contains(uniqueId)) {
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
    public void onLogin(final LoginEvent event) {
        final Player player = event.getPlayer();
        final Profile profile = this.client
                .profileService()
                .findProfileById(player.getUniqueId())
                .orElse(null);
        if (profile == null) {
            return;
        }

        this.updateName(profile, player.getUsername());

        final Optional<String> virtualHost = player.getVirtualHost().map(InetSocketAddress::getHostString);
        if (virtualHost.isPresent()
                && virtualHost.get().startsWith("link.")
                && profile.discordId().isEmpty()) {
            final String linkCode = this.client
                    .discordLinkService()
                    .createLinkCode(profile.id())
                    .code();
            event.setResult(ResultedEvent.ComponentResult.denied(render(
                    translatable(BASE_KEY.append("disconnect").append("link").key())
                            .arguments(text(linkCode)),
                    profile.locale())));
        }
    }

    @Subscribe
    public void onPostLogin(final PostLoginEvent event) {
        final Player player = event.getPlayer();
        try {
            this.client.profileService().recordLogin(player.getUniqueId());
        } catch (final LumenException e) {
            this.engine.logger().warn("Could not record login of {}", player.getUsername(), e);
        }
    }

    private void updateName(final Profile profile, final String username) {
        if (profile.name().equals(username)) {
            return;
        }

        final String previousName = profile.name();
        profile.name(username);
        try {
            this.client.profileService().saveProfile(profile);
        } catch (final LumenException e) {
            this.engine
                    .logger()
                    .warn("Could not rename profile {} from {} to {}", profile.id(), previousName, username, e);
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

    @Subscribe(priority = Short.MIN_VALUE)
    public void onDisconnect(final DisconnectEvent event) {
        this.engine.playerHolder().remove(event.getPlayer());
    }
}
