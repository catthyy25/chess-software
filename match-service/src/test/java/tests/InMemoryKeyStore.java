package tests;

import software.ulpgc.matchservice.architecture.ports.KeyStore;

import java.util.HashMap;
import java.util.Map;

public class InMemoryKeyStore implements KeyStore {
    private final Map<String, String> keys = new HashMap<>();

    @Override
    public void save(String code, String player, String key) {
        keys.put(code + player, key);
    }

    @Override
    public boolean exists(String code, String player, String key) {
        return key.equals(keys.get(code + player));
    }
}
