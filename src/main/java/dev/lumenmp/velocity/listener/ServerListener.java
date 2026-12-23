package dev.lumenmp.velocity.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import dev.lumenmp.velocity.VelocityEngine;
import net.kyori.adventure.text.minimessage.MiniMessage;

public final class ServerListener {

    private final VelocityEngine engine;

    public ServerListener(final VelocityEngine engine) {
        this.engine = engine;
    }

    @Subscribe
    public void onPing(final ProxyPingEvent event) {
        event.setPing(event.getPing()
                .asBuilder()
                .description(MiniMessage.miniMessage()
                        .deserialize("                  <b><yellow>LUMEN</yellow></b> <gray>[<gold>1.21.11+</gold>]</gray>"))
                .maximumPlayers(this.engine.slots())
                .build());
    }
}
