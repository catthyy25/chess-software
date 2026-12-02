package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;

public interface Rule {
    boolean allows(Board board, Move move);
}
