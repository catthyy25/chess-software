package software.ulpgc.registerservice.architecture.ports;

public interface PlayerGateway {
    String create(String name);
    void update(String id, String name, String avatar);
}
