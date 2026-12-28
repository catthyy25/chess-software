package software.ulpgc.registerservice.architecture.domain;

import software.ulpgc.registerservice.architecture.UseCase;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.ports.PasswordHasher;
import software.ulpgc.registerservice.architecture.ports.PlayerGateway;

public class ProfileEditor {
    private static final String DELETED_NAME = "Deleted player";
    private static final String DEFAULT_AVATAR = "default.png";
    private final PasswordHasher hasher;
    private final PlayerGateway players;

    public ProfileEditor(PasswordHasher hasher, PlayerGateway players) {
        this.hasher = hasher;
        this.players = players;
    }

    public boolean isOwner(User user, String password) {
        return password != null && hasher.hash(password).equals(user.password());
    }

    public User edited(User user, UseCase.Input input) {
        String username = input.get("username");
        String playerId = user.playerId() == null ? players.create(username) : user.playerId();
        players.update(playerId, username, input.get("avatar"));
        return new User(user.id(), input.get("name"), user.age(), input.get("email"), username,
                user.password(), user.type(), playerId);
    }

    public void anonymize(User user) {
        if (user.playerId() != null) players.update(user.playerId(), DELETED_NAME, DEFAULT_AVATAR);
    }
}
