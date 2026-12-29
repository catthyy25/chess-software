package software.ulpgc.matchservice.architecture.domain;

import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.PresenceStore;

import java.time.Clock;
import java.time.Duration;

public class PresenceMonitor {
    private static final Duration LIMIT = Duration.ofSeconds(15);
    private final PresenceStore store;
    private final Clock clock;

    public PresenceMonitor(PresenceStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    public void greet(Match match, String player) {
        store.save(match.code(), player, clock.instant());
    }

    public boolean isConnected(Match match, String player) {
        if (!store.exists(match.code(), player)) greet(match, player);
        return store.lastSeen(match.code(), player).plus(LIMIT).isAfter(clock.instant());
    }
}
