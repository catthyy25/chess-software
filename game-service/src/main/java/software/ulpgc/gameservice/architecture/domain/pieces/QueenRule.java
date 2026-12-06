package software.ulpgc.gameservice.architecture.domain.pieces;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;

public class QueenRule implements Rule {
    private final Rule straight;
    private final Rule diagonal;

    public QueenRule(Rule straight, Rule diagonal) {
        this.straight = straight;
        this.diagonal = diagonal;
    }

    @Override
    public boolean allows(Board board, Move move) {
        return straight.allows(board, move) || diagonal.allows(board, move);
    }
}

