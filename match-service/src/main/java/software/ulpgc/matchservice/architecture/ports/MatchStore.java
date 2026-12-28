package software.ulpgc.matchservice.architecture.ports;

import java.util.List;

public interface MatchStore {
    String load(String code);
    List<String> loadAllOf(String player);
    void save(String code, String value);
    void delete(String code);
    boolean exists(String code);
}
