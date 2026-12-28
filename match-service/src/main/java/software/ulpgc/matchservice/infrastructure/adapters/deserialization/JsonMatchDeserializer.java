package software.ulpgc.matchservice.infrastructure.adapters.deserialization;

import com.google.gson.Gson;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.deserialization.MatchDeserializer;

public class JsonMatchDeserializer implements MatchDeserializer {
    private final Gson gson = new Gson();

    @Override
    public Match deserialize(String json) {
        return gson.fromJson(json, Match.class);
    }
}
