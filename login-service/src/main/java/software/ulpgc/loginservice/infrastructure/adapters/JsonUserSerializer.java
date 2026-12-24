package software.ulpgc.loginservice.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.loginservice.application.domain.model.User;
import software.ulpgc.loginservice.application.ports.UserSerializer;

public class JsonUserSerializer implements UserSerializer {
    private final Gson gson = new Gson();

    @Override
    public String serialize(User user) {
        return gson.toJson(user);
    }
}
