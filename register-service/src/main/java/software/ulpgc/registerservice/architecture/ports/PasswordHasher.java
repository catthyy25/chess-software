package software.ulpgc.registerservice.architecture.ports;

public interface PasswordHasher {
    String hash(String password);
}
