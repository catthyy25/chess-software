package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;

public class BishopRule implements Rule {

    @Override
    public boolean allows(Board board, Move move) {
        return isDiagonal(move) && board.isPathClear(move.from(), move.to());
    }

    private boolean isDiagonal(Move move) {
        return fileDistance(move) == rankDistance(move);
    }

    private int fileDistance(Move move) {
        return Math.abs(move.from().file().ordinal() - move.to().file().ordinal());
    }

    private int rankDistance(Move move) {
        return Math.abs(move.from().rank().ordinal() - move.to().rank().ordinal());
    }

}
