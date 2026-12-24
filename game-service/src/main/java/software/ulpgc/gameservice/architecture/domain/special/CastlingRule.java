package software.ulpgc.gameservice.architecture.domain.special;

import software.ulpgc.gameservice.architecture.domain.CheckDetector;
import software.ulpgc.gameservice.architecture.model.CastlingRight;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.stream.Stream;

public class CastlingRule {
    private final CheckDetector check;

    public CastlingRule(CheckDetector check) {
        this.check = check;
    }

    public boolean allows(Position position, Move move) {
        return CastlingRight.of(move)
                .filter(right -> position.state().castlingRights().contains(right))
                .filter(right -> position.board().isPathClear(right.kingFrom(), right.rookFrom()))
                .filter(right -> isKingSafe(position, right))
                .isPresent();
    }

    private boolean isKingSafe(Position position, CastlingRight right) {
        return Stream.of(right.kingFrom(), right.rookTo())
                .noneMatch(square -> isAttacked(position, right, square));
    }

    private boolean isAttacked(Position position, CastlingRight right, Square square) {
        return check.isInCheck(position.board().move(right.kingFrom(), square), position.state().side());
    }
}
