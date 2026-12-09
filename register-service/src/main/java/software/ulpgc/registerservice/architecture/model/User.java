package software.ulpgc.registerservice.architecture.model;

public record User(String id, String name, int age, String email, String username, String password, UserType type, String playerId) {
}
