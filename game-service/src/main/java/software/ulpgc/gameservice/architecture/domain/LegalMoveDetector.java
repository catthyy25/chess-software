package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.stream.Stream;

public class LegalMoveDetector {
    private final MoveValidator validator;

    public LegalMoveDetector(MoveValidator validator) {
        this.validator = validator;
    }

    public boolean hasNoLegalMove(Position position) {
        return legalMovesIn(position).findAny().isEmpty();
    }

    public Stream<Move> legalMovesIn(Position position) {
        return Square.all()
                .filter(from -> !position.board().isEmpty(from))
                .flatMap(from -> Square.all().map(to -> new Move(from, to)))
                .filter(move -> isLegal(position, move));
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
