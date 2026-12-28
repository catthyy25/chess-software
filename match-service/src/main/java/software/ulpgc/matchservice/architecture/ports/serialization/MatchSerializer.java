package software.ulpgc.matchservice.architecture.ports.serialization;

import software.ulpgc.matchservice.architecture.model.Match;

public interface MatchSerializer {
    String serialize(Match match);
}
