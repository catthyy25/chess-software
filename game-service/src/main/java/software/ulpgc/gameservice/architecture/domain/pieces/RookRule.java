package software.ulpgc.gameservice.architecture.domain.pieces;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;

public class RookRule implements Rule {

    @Override
    public boolean allows(Board board, Move move) {
        return isStraight(move) && board.isPathClear(move.from(), move.to());
    }

    private boolean isStraight(Move move) {
        return move.from().file() == move.to().file() ||
                move.from().rank() == move.to().rank();
    }
}
