package software.ulpgc.playerservice.architecture.ports;

public interface PlayerStore {
    String load(String id);
    void save(String id, String player);
    boolean exists(String id);
}
