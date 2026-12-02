package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;

public class QueenRule implements Rule {
    private final Rule straight = new RookRule();
    private final Rule diagonal = new BishopRule();

    @Override
    public boolean allows(Board board, Move move) {
        return straight.allows(board, move) || diagonal.allows(board, move);
    }
}

