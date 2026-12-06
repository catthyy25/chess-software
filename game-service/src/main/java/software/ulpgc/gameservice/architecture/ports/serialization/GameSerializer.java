package software.ulpgc.gameservice.architecture.ports.serialization;

import software.ulpgc.gameservice.architecture.model.Game;

public interface GameSerializer {
    String serialize(Game game);
}
