package software.ulpgc.loginservice.application.domain.model;

public record User(String id, String name, int age, String email, String username, String type, String playerId) {
}
