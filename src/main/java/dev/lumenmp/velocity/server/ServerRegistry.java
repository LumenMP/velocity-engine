package dev.lumenmp.velocity.server;

import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import dev.lumenmp.client.exception.LumenException;
import dev.lumenmp.client.server.GameServer;
import dev.lumenmp.client.server.ServerService;
import org.slf4j.Logger;

import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class ServerRegistry {

    private static final String LOBBY_TYPE = "lobby";

    private final ProxyServer proxy;
    private final Logger logger;
    private final ServerService serverService;

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();

    private final Set<String> conflicts = new HashSet<>();

    private boolean failing;

    public ServerRegistry(final ProxyServer proxy, final Logger logger, final ServerService serverService) {
        this.proxy = proxy;
        this.logger = logger;
        this.serverService = serverService;
    }

    public synchronized void sync() {
        final Map<String, GameServer> servers;
        try {
            servers = this.serverService.findAll().stream()
                    .collect(Collectors.toMap(GameServer::name, Function.identity()));
        } catch (final LumenException e) {
            if (!this.failing) {
                this.logger.warn("Could not fetch servers, keeping the current ones: {}", e.getMessage());
            }
            this.failing = true;
            return;
        }

        if (this.failing) {
            this.logger.info("Servers are being fetched again");
            this.failing = false;
        }

        this.conflicts.retainAll(servers.keySet());
        this.entries.forEach((name, entry) -> {
            if (!entry.server().equals(servers.get(name))) {
                this.unregister(name, entry);
            }
        });
        servers.forEach((name, server) -> {
            if (!this.entries.containsKey(name)) {
                this.register(server);
            }
        });
    }

    public Optional<RegisteredServer> findLobby(final Set<String> excluded) {
        return this.entries.values().stream()
                .filter(entry -> entry.server().type().equals(LOBBY_TYPE))
                .filter(entry -> !excluded.contains(entry.server().name()))
                .map(Entry::registered)
                .min(Comparator.comparingInt(
                        server -> server.getPlayersConnected().size()));
    }

    private void register(final GameServer server) {
        final String name = server.name();
        if (this.proxy.getServer(name).isPresent()) {
            if (this.conflicts.add(name)) {
                this.logger.warn("Ignoring server {}: the name is already used, probably in velocity.toml", name);
            }
            return;
        }

        final var address = InetSocketAddress.createUnresolved(server.host(), server.port());
        this.entries.put(name, new Entry(server, this.proxy.registerServer(new ServerInfo(name, address))));
        this.logger.info("Registered server {} ({}) at {}:{}", name, server.type(), server.host(), server.port());
    }

    private void unregister(final String name, final Entry entry) {
        this.proxy.unregisterServer(entry.registered().getServerInfo());
        this.entries.remove(name);
        this.logger.info("Unregistered server {}", name);
    }

    private record Entry(GameServer server, RegisteredServer registered) {}
}
