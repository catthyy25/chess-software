package software.ulpgc.playerservice.architecture.ports.deserialization;

import software.ulpgc.playerservice.architecture.model.Player;

public interface PlayerDeserializer {
    Player deserialize(String data);
}
