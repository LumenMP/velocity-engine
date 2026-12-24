package dev.lumenmp.velocity.permission;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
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
    private static final Duration RETRY_DELAY = Duration.ofSeconds(5);

    private final LumenClient client;
    private final Logger logger;
    private final PermissionProvider fallback;
    private final Cache<UUID, Boolean> failures;

    public AdminPermissionProvider(final LumenClient client, final Logger logger, final PermissionProvider fallback) {
        this.client = client;
        this.logger = logger;
        this.fallback = fallback;
        this.failures = CacheBuilder.newBuilder().expireAfterWrite(RETRY_DELAY).build();
    }

    @Override
    public PermissionFunction createFunction(final PermissionSubject subject) {
        final PermissionFunction function = this.fallback.createFunction(subject);
        if (!(subject instanceof final Player player)) {
            return function;
        }

        final UUID uniqueId = player.getUniqueId();
        return permission ->
                this.isAdmin(uniqueId) ? Tristate.TRUE : function.getPermissionValue(permission);
    }

    private boolean isAdmin(final UUID uniqueId) {
        if (this.failures.getIfPresent(uniqueId) != null) {
            return false;
        }

        try {
            return this.client.rankService().findActiveRanksByOwner(uniqueId).stream()
                    .anyMatch(rank -> rank.rankType().equalsIgnoreCase(ADMIN_RANK));
        } catch (final RuntimeException exception) {
            this.failures.put(uniqueId, true);
            this.logger.warn(
                    "Failed to resolve the ranks of {}, admin permissions are not granted", uniqueId, exception);
            return false;
        }
    }
}
