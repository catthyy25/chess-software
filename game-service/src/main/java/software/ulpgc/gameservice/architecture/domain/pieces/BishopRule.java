package software.ulpgc.gameservice.architecture.domain.pieces;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;

public class BishopRule implements Rule {

    @Override
    public boolean allows(Board board, Move move) {
        return isDiagonal(move) && board.isPathClear(move.from(), move.to());
    }

    private boolean isDiagonal(Move move) {
        return move.fileDistance() == move.rankDistance();
    }
}
