package software.ulpgc.matchservice.architecture.ports.serialization;

import software.ulpgc.matchservice.architecture.model.Match;

import java.util.List;

public interface MatchSerializer {
    String serialize(Match match);
    String serialize(Match match, String key);
    String serialize(List<Match> matches);
}
