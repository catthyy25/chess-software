package software.ulpgc.gameservice.architecture.ports.serialization;

import software.ulpgc.gameservice.architecture.model.Board;

public interface BoardSerializer {
    String serialize(Board board);
}
