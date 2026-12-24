package software.ulpgc.registerservice.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.ports.serialization.UserSerializer;

public class JsonUserResponseSerializer implements UserSerializer {
    private final Gson gson = new Gson();

    @Override
    public String serialize(User user) {
        return gson.toJson(UserResponse.from(user));
    }
}
