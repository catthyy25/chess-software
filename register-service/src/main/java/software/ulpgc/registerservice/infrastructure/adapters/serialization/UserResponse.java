package software.ulpgc.registerservice.infrastructure.adapters.serialization;

import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.model.UserType;

public record UserResponse(String id, String name, int age, String email, String username, UserType type, String playerId) {

    public static UserResponse from(User user) {
        return new UserResponse(user.id(), user.name(), user.age(), user.email(),
                user.username(), user.type(), user.playerId());
    }
}
