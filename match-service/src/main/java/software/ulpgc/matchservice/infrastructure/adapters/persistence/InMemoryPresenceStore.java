package software.ulpgc.matchservice.infrastructure.adapters.persistence;

import software.ulpgc.matchservice.architecture.ports.PresenceStore;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPresenceStore implements PresenceStore {
    private final Map<String, Instant> moments = new ConcurrentHashMap<>();

    @Override
    public Instant lastSeen(String code, String player) {
        return moments.get(code + player);
    }

    @Override
    public void save(String code, String player, Instant moment) {
        moments.put(code + player, moment);
    }

    @Override
    public boolean exists(String code, String player) {
        return moments.containsKey(code + player);
    }
}
