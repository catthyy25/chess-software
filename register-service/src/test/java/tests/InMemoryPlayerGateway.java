package tests;

import software.ulpgc.registerservice.architecture.ports.PlayerGateway;

import java.util.HashMap;
import java.util.Map;

public class InMemoryPlayerGateway implements PlayerGateway {
    private final Map<String, String> players = new HashMap<>();

    @Override
    public String create(String name) {
        String id = "player-" + (players.size() + 1);
        players.put(id, name);
        return id;
    }

    @Override
    public void update(String id, String name, String avatar) {
        players.put(id, name + " " + avatar);
    }

    public Map<String, String> players() {
        return players;
    }
}
