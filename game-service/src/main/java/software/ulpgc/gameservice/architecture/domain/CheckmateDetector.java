package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.model.Position;

public class CheckmateDetector {
    private final CheckDetector check;
    private final LegalMoveDetector legalMoves;

    public CheckmateDetector(CheckDetector check, LegalMoveDetector legalMoves) {
        this.check = check;
        this.legalMoves = legalMoves;
    }

    public boolean isCheckmate(Position position) {
        return check.isInCheck(position.board(), position.state().side()) && legalMoves.hasNoLegalMove(position);
    }
}
