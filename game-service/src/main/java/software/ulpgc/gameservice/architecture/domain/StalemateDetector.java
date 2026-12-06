package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.model.Position;

public class StalemateDetector {
    private final CheckDetector check;
    private final LegalMoveDetector legalMoves;

    public StalemateDetector(CheckDetector check, LegalMoveDetector legalMoves) {
        this.check = check;
        this.legalMoves = legalMoves;
    }

    public boolean isStalemate(Position position) {
        return !check.isInCheck(position.board(), position.state().side()) && legalMoves.hasNoLegalMove(position);
    }
}
