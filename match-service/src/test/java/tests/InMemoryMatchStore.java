package tests;

import software.ulpgc.matchservice.architecture.ports.MatchStore;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class InMemoryMatchStore implements MatchStore {
    private final Map<String, String> matches = new HashMap<>();

    @Override
    public String load(String code) {
        return matches.get(code);
    }

    @Override
    public List<String> loadAllOf(String player) {
        return matches.values().stream().filter(match -> match.contains("\"" + player + "\"")).toList();
    }

    @Override
    public void save(String code, String value) {
        matches.put(code, value);
    }

    @Override
    public void delete(String code) {
        matches.remove(code);
    }

    @Override
    public boolean exists(String code) {
        return matches.containsKey(code);
    }
}
