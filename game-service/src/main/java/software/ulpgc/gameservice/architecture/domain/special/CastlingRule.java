package software.ulpgc.gameservice.architecture.domain.special;

import software.ulpgc.gameservice.architecture.model.CastlingRight;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.Move;

public class CastlingRule {
    public boolean allows(Position position, Move move){
        return CastlingRight.of(move)
                .filter(right -> position.state().castlingRights().contains(right))
                .filter(right -> position.board().isPathClear(right.kingFrom(), right.rookFrom()))
                .isPresent();
    }
}
