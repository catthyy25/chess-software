package tests;

import software.ulpgc.registerservice.architecture.ports.UserStore;
import software.ulpgc.registerservice.infrastructure.adapters.deserialization.JsonUserDeserializer;

import java.util.HashMap;
import java.util.Map;

public class InMemoryUserStore implements UserStore {
    private final Map<String, String> users = new HashMap<>();

    @Override
    public String load(String id) {
        return users.get(id);
    }

    @Override
    public void save(String id, String value) {
        users.put(id, value);
    }

    @Override
    public void delete(String id) {
        users.remove(id);
    }

    @Override
    public boolean exists(String id) {
        return users.containsKey(id);
    }

    @Override
    public boolean existsUsername(String username) {
        return users.values().stream()
                .map(new JsonUserDeserializer()::deserialize)
                .anyMatch(user -> user.username().equals(username));
    }

    @Override
    public boolean existsEmail(String email) {
        return users.values().stream()
                .map(new JsonUserDeserializer()::deserialize)
                .anyMatch(user -> user.email().equalsIgnoreCase(email));
    }
}
