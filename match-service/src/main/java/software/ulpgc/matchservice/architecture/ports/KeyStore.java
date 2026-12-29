package software.ulpgc.matchservice.architecture.ports;

public interface KeyStore {
    void save(String code, String player, String key);
    boolean exists(String code, String player, String key);
}
