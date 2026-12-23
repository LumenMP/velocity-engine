package dev.lumenmp.velocity.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.ProfileService;
import dev.lumenmp.velocity.player.LumenPlayer;
import net.kyori.adventure.text.Component;

import java.util.UUID;

import static dev.kurai.i18n4j.TranslationKey.translationKey;

public final class PlayerListener {

    private final LumenClient client;

    public PlayerListener(final LumenClient client) {
        this.client = client;
    }

    @Subscribe
    public void onPreLogin(final PreLoginEvent event) {
        final UUID uniqueId = event.getUniqueId();
        if (uniqueId == null) {
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(Component.text("Invalid Unique ID")));
            return;
        }

        final String username = event.getUsername();
        final ProfileService profileService = this.client.profileService();
        if (profileService.findProfileById(uniqueId).isEmpty()) {
            profileService.createRequest(uniqueId, username);
        }
    }

    @Subscribe
    public void onServerPostConnect(final ServerPostConnectEvent event) {
        if (event.getPreviousServer() != null) {
            return;
        }

        final LumenPlayer lumenPlayer = LumenPlayer.player(event.getPlayer());
        lumenPlayer.sendMessage(translationKey("proxy.welcome_message"));
    }
}
