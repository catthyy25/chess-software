package software.ulpgc.gameservice.architecture.domain.pieces;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;

public class KingRule implements Rule {
    @Override
    public boolean allows(Board board, Move move) {
        return isOneStep(move);
    }

    private boolean isOneStep(Move move) {
        return move.fileDistance() <= 1 && move.rankDistance() <= 1;
    }
}


