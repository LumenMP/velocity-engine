package dev.lumenmp.velocity.command.permission;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.velocitypowered.api.proxy.Player;
import dev.lumenmp.client.LumenClient;

import java.time.Duration;
import java.util.UUID;

public final class RankWeightResolver {

    private static final Duration CACHE_DURATION = Duration.ofSeconds(5);

    private final LumenClient client;
    private final LoadingCache<UUID, Integer> weights;

    public RankWeightResolver(final LumenClient client) {
        this.client = client;
        this.weights = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_DURATION)
                .build(CacheLoader.from(this::findHighestWeight));
    }

    public boolean hasWeight(final Player player, final int requiredWeight) {
        return this.weights.getUnchecked(player.getUniqueId()) >= requiredWeight;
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
