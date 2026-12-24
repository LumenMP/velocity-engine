package dev.lumenmp.velocity.command.permission;

import com.velocitypowered.api.proxy.Player;
import dev.lumenmp.client.LumenClient;

import java.util.UUID;

public final class RankWeightResolver {

    private final LumenClient client;

    public RankWeightResolver(final LumenClient client) {
        this.client = client;
    }

    public boolean hasWeight(final Player player, final int requiredWeight) {
        return this.findHighestWeight(player.getUniqueId()) >= requiredWeight;
    }

    private int findHighestWeight(final UUID uniqueId) {
        return this.client.rankService().findActiveRanksByOwner(uniqueId).stream()
                .mapToInt(rank -> this.client
                        .rankTypeService()
                        .findRankTypeById(rank.rankType())
                        .orElseThrow()
                        .weight())
                .max()
                .orElse(Integer.MIN_VALUE);
    }
}
