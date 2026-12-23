package dev.lumenmp.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.velocity.command.LobbyCommand;
import dev.lumenmp.velocity.listener.InitialServerListener;
import dev.lumenmp.velocity.listener.LobbyFallbackListener;
import dev.lumenmp.velocity.listener.PlayerListener;
import dev.lumenmp.velocity.server.ServerRegistry;
import org.slf4j.Logger;

import java.time.Duration;

@Plugin(id = "velocity-lumen", name = "Velocity-Engine", authors = "kurai")
public final class VelocityEngine {

    private static final Duration SERVER_SYNC_INTERVAL = Duration.ofSeconds(2);

    private final ProxyServer server;
    private final Logger logger;

    private final LumenClient client;

    @Inject
    public VelocityEngine(final ProxyServer server, final Logger logger) {
        this.server = server;
        this.logger = logger;

        final String baseUrl = System.getenv("LUMEN_CLIENT_BASE_URL");
        final String apiKey = System.getenv("LUMEN_CLIENT_API_KEY");

        this.client = new LumenClient(baseUrl, apiKey);
    }

    @Subscribe
    public void onInitialize(final ProxyInitializeEvent event) {
        final EventManager eventManager = this.server.getEventManager();
        eventManager.register(this, new PlayerListener(this.client));

        final var serverRegistry = new ServerRegistry(this.server, this.logger, this.client.serverService());
        final CommandManager commandManager = this.server.getCommandManager();
        commandManager.register(
                commandManager.metaBuilder("hub").aliases("lobby").plugin(this).build(),
                new LobbyCommand(serverRegistry));

        eventManager.register(this, new InitialServerListener(serverRegistry));
        eventManager.register(this, new LobbyFallbackListener(serverRegistry));
        this.server
                .getScheduler()
                .buildTask(this, serverRegistry::sync)
                .repeat(SERVER_SYNC_INTERVAL)
                .schedule();
    }
}
