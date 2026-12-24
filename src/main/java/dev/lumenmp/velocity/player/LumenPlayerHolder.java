package dev.lumenmp.velocity.player;

import com.velocitypowered.api.proxy.Player;
import dev.lumenmp.client.LumenClient;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class LumenPlayerHolder {

    private static LumenPlayerHolder instance;

    private final Map<Player, LumenPlayer> holder;

    private final LumenClient client;

    public LumenPlayerHolder(final LumenClient client) {
        this.holder = new ConcurrentHashMap<>();
        this.client = client;

        instance = this;
    }

    public static LumenPlayerHolder instance() {
        return instance;
    }

    public LumenPlayer player(final Player player) {
        return this.holder.computeIfAbsent(player, p -> new LumenPlayer(p, this.client));
    }

    public void remove(final Player player) {
        this.holder.remove(player);
    }
}
