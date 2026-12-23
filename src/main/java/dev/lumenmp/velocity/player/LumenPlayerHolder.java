package dev.lumenmp.velocity.player;

import com.google.common.collect.Maps;
import com.velocitypowered.api.proxy.Player;
import dev.lumenmp.client.LumenClient;

import java.util.Map;

public final class LumenPlayerHolder {

    private static LumenPlayerHolder instance;

    private final Map<Player, LumenPlayer> holder;

    private final LumenClient client;

    public LumenPlayerHolder(final LumenClient client) {
        this.holder = Maps.newHashMap();
        this.client = client;

        instance = this;
    }

    public static LumenPlayerHolder instance() {
        return instance;
    }

    public LumenPlayer player(final Player player) {
        return this.holder.computeIfAbsent(player, p -> new LumenPlayer(p, this.client));
    }
}
