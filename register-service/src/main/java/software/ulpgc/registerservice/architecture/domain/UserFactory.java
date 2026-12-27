package software.ulpgc.registerservice.architecture.domain;

import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.model.UserType;
import software.ulpgc.registerservice.architecture.ports.PasswordHasher;
import software.ulpgc.registerservice.architecture.ports.PlayerGateway;

import java.util.UUID;

public class UserFactory {
    private final PasswordHasher hasher;
    private final PlayerGateway players;

    public UserFactory(PasswordHasher hasher, PlayerGateway players) {
        this.hasher = hasher;
        this.players = players;
    }

    public User userFrom(UseCase.Input input) {
        return new User(UUID.randomUUID().toString(), input.get("name"), Integer.parseInt(input.get("age")),
                input.get("email"), input.get("username"), hasher.hash(input.get("password")),
                UserType.valueOf(input.get("type")), players.create(input.get("username")));
    }
}
