package dev.lumenmp.velocity.maintenance;

import com.google.common.collect.Sets;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;

import java.util.Set;
import java.util.UUID;

public final class MaintenanceService {

    private final Set<String> allowedRanks = Sets.newHashSet("admin");
    private final Set<UUID> allowedPlayers = Sets.newHashSet();

    private MaintenanceState state = MaintenanceState.STAFF_ONLY;

    public boolean allowRank(final String rankTypeId) {
        return this.allowedRanks.add(rankTypeId);
    }

    public boolean denyRank(final String rankTypeId) {
        return this.allowedRanks.remove(rankTypeId);
    }

    @Contract(pure = true)
    public @NonNull @Unmodifiable Set<String> allowedRanks() {
        return Set.copyOf(this.allowedRanks);
    }

    public boolean allowPlayer(final UUID uniqueId) {
        return this.allowedPlayers.add(uniqueId);
    }

    public boolean denyPlayer(final UUID uniqueId) {
        return this.allowedPlayers.remove(uniqueId);
    }

    @Contract(pure = true)
    public @NonNull @Unmodifiable Set<UUID> allowedPlayers() {
        return Set.copyOf(this.allowedPlayers);
    }

    public MaintenanceState state() {
        return this.state;
    }

    public void state(final MaintenanceState state) {
        this.state = state;
    }
}
