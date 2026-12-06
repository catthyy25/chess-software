package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.board.Square;

public class LegalMoveDetector {
    private final MoveValidator validator;

    public LegalMoveDetector(MoveValidator validator) {
        this.validator = validator;
    }

    public boolean hasNoLegalMove(Position position) {
        return Square.all()
                .filter(from -> !position.board().isEmpty(from))
                .flatMap(from -> Square.all().map(to -> new Move(from, to)))
                .noneMatch(move -> isLegal(position, move));
    }

    private boolean isLegal(Position position, Move move) {
        try {
            validator.validate(position, move);
            return true;
        } catch (MoveException e) {
            return false;
        }
    }
}
