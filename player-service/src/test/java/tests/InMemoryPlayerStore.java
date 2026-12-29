package tests;

import software.ulpgc.playerservice.architecture.ports.PlayerStore;

import java.util.HashMap;
import java.util.Map;

public class InMemoryPlayerStore implements PlayerStore {
    private final Map<String, String> players = new HashMap<>();

    @Override
    public String load(String id) {
        return players.get(id);
    }

    @Override
    public void save(String id, String player) {
        players.put(id, player);
    }

    @Override
    public boolean exists(String id) {
        return players.containsKey(id);
    }
}
