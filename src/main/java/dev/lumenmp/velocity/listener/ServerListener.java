package dev.lumenmp.velocity.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.proxy.server.ServerPing;
import dev.lumenmp.velocity.VelocityEngine;
import dev.lumenmp.velocity.maintenance.MaintenanceState;
import net.kyori.adventure.text.minimessage.MiniMessage;

public final class ServerListener {

    private final VelocityEngine engine;

    public ServerListener(final VelocityEngine engine) {
        this.engine = engine;
    }

    @Subscribe
    public void onPing(final ProxyPingEvent event) {
        final ServerPing.Builder builder = event.getPing()
                .asBuilder()
                .description(MiniMessage.miniMessage()
                        .deserialize(
                                "                  <b><yellow>LUMEN</yellow></b> <gray>[<gold>1.21.11+</gold>]</gray>"))
                .maximumPlayers(this.engine.slots());

        if (this.engine.maintenanceService().state() != MaintenanceState.DISABLED) {
            builder.version(new ServerPing.Version(
                    -1,
                    "§cMaintenance... §7%d§8/§7%d"
                            .formatted(this.engine.server().getPlayerCount(), this.engine.slots())));
        }

        event.setPing(builder.build());
    }
}
