package dev.lumenmp.velocity.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.KickedFromServerEvent;
import dev.lumenmp.velocity.server.ServerRegistry;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LobbyFallbackListener {

    private static final long AVOID_NANOS = Duration.ofSeconds(15).toNanos();

    private final ServerRegistry serverRegistry;

    private final Map<UUID, Map<String, Long>> lostServers = new ConcurrentHashMap<>();

    public LobbyFallbackListener(final ServerRegistry serverRegistry) {
        this.serverRegistry = serverRegistry;
    }

    @Subscribe
    public void onKickedFromServer(final KickedFromServerEvent event) {
        if (event.getResult() instanceof KickedFromServerEvent.Notify) {
            return;
        }

        final long now = System.nanoTime();
        final Map<String, Long> lost =
                this.lostServers.computeIfAbsent(event.getPlayer().getUniqueId(), _ -> new ConcurrentHashMap<>());
        lost.values().removeIf(lostAt -> now - lostAt >= AVOID_NANOS);
        lost.put(event.getServer().getServerInfo().getName(), now);

        this.serverRegistry
                .findLobby(lost.keySet())
                .ifPresent(lobby -> event.setResult(KickedFromServerEvent.RedirectPlayer.create(lobby)));
    }

    @Subscribe
    public void onDisconnect(final DisconnectEvent event) {
        this.lostServers.remove(event.getPlayer().getUniqueId());
    }
}
