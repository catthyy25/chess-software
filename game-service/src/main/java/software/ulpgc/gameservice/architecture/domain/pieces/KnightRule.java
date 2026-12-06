package software.ulpgc.gameservice.architecture.domain.pieces;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;

public class KnightRule implements Rule {
    @Override
    public boolean allows(Board board, Move move) {
        return isLShaped(move);
    }

    private boolean isLShaped(Move move) {
        return (move.fileDistance() == 1 && move.rankDistance() == 2)
        || (move.fileDistance() == 2 && move.rankDistance() == 1);
    }


}
