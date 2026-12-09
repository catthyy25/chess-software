package software.ulpgc.registerservice.infrastructure.adapters.deserialization;

import com.google.gson.Gson;
import software.ulpgc.registerservice.architecture.model.User;
import software.ulpgc.registerservice.architecture.ports.deserialization.UserDeserializer;

public class JsonUserDeserializer implements UserDeserializer {
    private final Gson gson = new Gson();

    @Override
    public User deserialize(String json) {
        return gson.fromJson(json, User.class);
    }
}
