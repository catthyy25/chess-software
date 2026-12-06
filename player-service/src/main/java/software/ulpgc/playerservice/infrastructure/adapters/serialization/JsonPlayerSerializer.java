package software.ulpgc.playerservice.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.playerservice.architecture.model.Player;
import software.ulpgc.playerservice.architecture.ports.serialization.PlayerSerializer;

public class JsonPlayerSerializer implements PlayerSerializer {
    private final Gson gson = new Gson();

    @Override
    public String serialize(Player player) {
        return gson.toJson(player);
    }
}
