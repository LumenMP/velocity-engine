package dev.lumenmp.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.velocity.listener.PlayerListener;
import org.slf4j.Logger;

@Plugin(id = "velocity-lumen", name = "Velocity-Engine", authors = "kurai")
public final class VelocityEngine {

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
        this.server.getEventManager().register(this, new PlayerListener(this.client));
    }
}
