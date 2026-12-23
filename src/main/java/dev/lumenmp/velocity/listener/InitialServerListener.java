package dev.lumenmp.velocity.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import dev.lumenmp.velocity.server.ServerRegistry;

import java.util.Set;

public final class InitialServerListener {

    private final ServerRegistry serverRegistry;

    public InitialServerListener(final ServerRegistry serverRegistry) {
        this.serverRegistry = serverRegistry;
    }

    @Subscribe
    public void onChooseInitialServer(final PlayerChooseInitialServerEvent event) {
        this.serverRegistry.findLobby(Set.of()).ifPresent(event::setInitialServer);
    }
}
