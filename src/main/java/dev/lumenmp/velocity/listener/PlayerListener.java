package dev.lumenmp.velocity.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.ProfileService;
import net.kyori.adventure.text.Component;

import java.util.UUID;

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
        if (username == null) {
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(Component.text("Invalid Username")));
            return;
        }

        final ProfileService profileService = this.client.profileService();
        if (profileService.findProfileById(uniqueId).isEmpty()) {
            profileService.createRequest(uniqueId, username);
        }
    }
}
