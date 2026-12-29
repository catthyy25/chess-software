package software.ulpgc.matchservice.architecture.domain;

import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.KeyStore;

import java.util.UUID;

public class SeatKeys {
    private final KeyStore store;

    public SeatKeys(KeyStore store) {
        this.store = store;
    }

    public String give(String code, String player) {
        String key = UUID.randomUUID().toString();
        store.save(code, player, key);
        return key;
    }

    public boolean open(Match match, String player, String key) {
        return player != null && key != null && match.has(player) && store.exists(match.code(), player, key);
    }
}
