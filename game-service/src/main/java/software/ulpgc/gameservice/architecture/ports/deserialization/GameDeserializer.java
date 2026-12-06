package software.ulpgc.gameservice.architecture.ports.deserialization;

import software.ulpgc.gameservice.architecture.model.Game;

public interface GameDeserializer {
    Game deserialize(String data);
}
