package software.ulpgc.matchservice.architecture.ports;

import java.time.Instant;

public interface PresenceStore {
    Instant lastSeen(String code, String player);
    void save(String code, String player, Instant moment);
    boolean exists(String code, String player);
}
