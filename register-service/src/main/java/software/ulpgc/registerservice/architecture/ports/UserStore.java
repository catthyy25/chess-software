package software.ulpgc.registerservice.architecture.ports;

public interface UserStore {
    String load(String id);
    void save(String id, String value);
    boolean exists(String id);
    boolean existsUsername(String username);
    boolean existsEmail(String email);
}
