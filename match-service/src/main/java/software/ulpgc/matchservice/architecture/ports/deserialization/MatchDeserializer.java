package software.ulpgc.matchservice.architecture.ports.deserialization;

import software.ulpgc.matchservice.architecture.model.Match;

public interface MatchDeserializer {
    Match deserialize(String value);
}
