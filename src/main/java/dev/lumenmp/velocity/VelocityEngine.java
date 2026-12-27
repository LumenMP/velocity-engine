package dev.lumenmp.velocity;

import com.crowdin.client.Client;
import com.crowdin.client.core.model.Credentials;
import com.google.inject.Inject;
import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.kurai.i18n4j.TranslationStore;
import dev.kurai.i18n4j.adventure.BuiltinMiniMessageTranslator;
import dev.kurai.i18n4j.crowdin.CrowdinTranslationProvider;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.velocity.command.*;
import dev.lumenmp.velocity.listener.InitialServerListener;
import dev.lumenmp.velocity.listener.LobbyFallbackListener;
import dev.lumenmp.velocity.listener.PlayerListener;
import dev.lumenmp.velocity.listener.ServerListener;
import dev.lumenmp.velocity.maintenance.MaintenanceService;
import dev.lumenmp.velocity.player.LumenPlayerHolder;
import dev.lumenmp.velocity.server.ServerRegistry;
import net.kyori.adventure.translation.GlobalTranslator;
import org.slf4j.Logger;
import revxrsal.commands.velocity.VelocityVisitors;

import java.time.Duration;

@Plugin(id = "velocity-lumen", name = "Velocity-Engine", authors = "kurai")
public final class VelocityEngine {

    private static final Duration SERVER_SYNC_INTERVAL = Duration.ofSeconds(5);

    private final ProxyServer server;
    private final Logger logger;

    private final LumenClient client;

    private final LumenPlayerHolder playerHolder;
    private final MaintenanceService maintenanceService;
    private final TranslationStore translationStore;

    private int slots = 250;

    @Inject
    public VelocityEngine(final ProxyServer server, final Logger logger) {
        this.server = server;
        this.logger = logger;

        final String baseUrl = System.getenv("LUMEN_CLIENT_BASE_URL");
        final String apiKey = System.getenv("LUMEN_CLIENT_API_KEY");

        this.client = new LumenClient(baseUrl, apiKey, System.getenv("LUMEN_CLIENT_REDIS_URL"));

        this.maintenanceService = new MaintenanceService();
        this.playerHolder = new LumenPlayerHolder(this.client);
        this.translationStore = TranslationStore.translationStore();
        final CrowdinTranslationProvider translationProvider =
                new CrowdinTranslationProvider(Long.parseLong(System.getenv("CROWDIN_PROJECT_ID")));
        final var translations = translationProvider.provideTranslations(
                new Client(new Credentials(System.getenv("CROWDIN_TOKEN"), null)));
        this.logger.info("Loaded {} translations", translations.size());
        this.translationStore.insertMany(translations);

        GlobalTranslator.translator().addSource(new BuiltinMiniMessageTranslator(this.translationStore));
    }

    @Subscribe
    public void onInitialize(final ProxyInitializeEvent event) {
        final EventManager eventManager = this.server.getEventManager();
        eventManager.register(this, new PlayerListener(this.client, this));
        eventManager.register(this, new ServerListener(this));

        final var serverRegistry = new ServerRegistry(this.server, this.logger, this.client.serverService());
        final var lamp = LampFactory.create(this, this.server, this.client);
        lamp.register(
                new AdminCommands(this, this.client),
                new PlayerCommands(this, this.client, serverRegistry),
                new MaintenanceCommand(this.client, this.maintenanceService),
                new SlotsCommand(this));
        lamp.accept(VelocityVisitors.brigadier(this.server));

        eventManager.register(this, new InitialServerListener(serverRegistry));
        eventManager.register(this, new LobbyFallbackListener(serverRegistry));
        this.server
                .getScheduler()
                .buildTask(this, serverRegistry::sync)
                .repeat(SERVER_SYNC_INTERVAL)
                .schedule();
        this.client
                .serverService()
                .onChange(() -> this.server
                        .getScheduler()
                        .buildTask(this, serverRegistry::sync)
                        .schedule());
    }

    @Subscribe
    public void onShutdown(final ProxyShutdownEvent event) {
        this.client.close();
    }

    public ProxyServer server() {
        return this.server;
    }

    public Logger logger() {
        return this.logger;
    }

    public LumenPlayerHolder playerHolder() {
        return this.playerHolder;
    }

    public MaintenanceService maintenanceService() {
        return this.maintenanceService;
    }

    public TranslationStore translationStore() {
        return this.translationStore;
    }

    public int slots() {
        return this.slots;
    }

    public void slots(final int slots) {
        this.slots = slots;
    }
}
