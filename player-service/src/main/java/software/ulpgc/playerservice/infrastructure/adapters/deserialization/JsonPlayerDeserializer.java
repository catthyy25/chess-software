package software.ulpgc.playerservice.infrastructure.adapters.deserialization;

import com.google.gson.Gson;
import software.ulpgc.playerservice.architecture.model.Player;
import software.ulpgc.playerservice.architecture.ports.deserialization.PlayerDeserializer;

public class JsonPlayerDeserializer implements PlayerDeserializer {
    private final Gson gson = new Gson();

    @Override
    public Player deserialize(String json) {
        return gson.fromJson(json, Player.class);
    }
}
