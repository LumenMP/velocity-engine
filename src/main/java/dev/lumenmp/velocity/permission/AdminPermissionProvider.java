package dev.lumenmp.velocity.permission;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.velocitypowered.api.permission.PermissionFunction;
import com.velocitypowered.api.permission.PermissionProvider;
import com.velocitypowered.api.permission.PermissionSubject;
import com.velocitypowered.api.permission.Tristate;
import com.velocitypowered.api.proxy.Player;
import dev.lumenmp.client.LumenClient;
import org.slf4j.Logger;

import java.time.Duration;
import java.util.UUID;

public final class AdminPermissionProvider implements PermissionProvider {

    private static final String ADMIN_RANK = "admin";
    private static final Duration CACHE_DURATION = Duration.ofSeconds(5);

    private final LumenClient client;
    private final Logger logger;
    private final PermissionProvider fallback;
    private final LoadingCache<UUID, Boolean> admins;

    public AdminPermissionProvider(final LumenClient client, final Logger logger, final PermissionProvider fallback) {
        this.client = client;
        this.logger = logger;
        this.fallback = fallback;
        this.admins =
                CacheBuilder.newBuilder().expireAfterWrite(CACHE_DURATION).build(CacheLoader.from(this::findAdmin));
    }

    @Override
    public PermissionFunction createFunction(final PermissionSubject subject) {
        final PermissionFunction function = this.fallback.createFunction(subject);
        if (!(subject instanceof final Player player)) {
            return function;
        }

        final UUID uniqueId = player.getUniqueId();
        return permission ->
                this.admins.getUnchecked(uniqueId) ? Tristate.TRUE : function.getPermissionValue(permission);
    }

    private boolean findAdmin(final UUID uniqueId) {
        try {
            return this.client.rankService().findActiveRanksByOwner(uniqueId).stream()
                    .anyMatch(rank -> rank.rankType().equalsIgnoreCase(ADMIN_RANK));
        } catch (final RuntimeException exception) {
            this.logger.warn(
                    "Failed to resolve the ranks of {}, admin permissions are not granted", uniqueId, exception);
            return false;
        }
    }
}
