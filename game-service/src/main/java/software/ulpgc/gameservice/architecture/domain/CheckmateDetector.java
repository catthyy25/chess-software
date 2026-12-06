package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.board.Square;

public class CheckmateDetector {
    private final MoveValidator validator;
    private final CheckDetector check;

    public CheckmateDetector(MoveValidator validator, CheckDetector check) {
        this.validator = validator;
        this.check = check;
    }

    public boolean isCheckmate(Position position) {
        return check.isInCheck(position.board(), position.state().side()) && !hasLegalMove(position);
    }

    private boolean hasLegalMove(Position position) {
        return Square.all()
                .filter(from -> !position.board().isEmpty(from))
                .flatMap(from -> Square.all().map(to -> new Move(from, to)))
                .anyMatch(move -> isLegal(position, move));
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