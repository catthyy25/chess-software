package software.ulpgc.matchservice.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.serialization.MatchSerializer;

import java.util.List;

public class JsonMatchSerializer implements MatchSerializer {
    private final Gson gson = new Gson();

    @Override
    public String serialize(Match match) {
        return gson.toJson(match);
    }

    @Override
    public String serialize(List<Match> matches) {
        return gson.toJson(matches);
    }
}
