package software.ulpgc.matchservice.architecture.ports;

public interface MatchStore {
    String load(String code);
    void save(String code, String value);
    boolean exists(String code);
}
