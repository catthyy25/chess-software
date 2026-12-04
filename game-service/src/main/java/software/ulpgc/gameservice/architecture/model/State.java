package software.ulpgc.gameservice.architecture.model;

import software.ulpgc.gameservice.architecture.model.board.Color;

import java.util.Set;
import java.util.stream.Collectors;

public class State {
    private final Color side;
    private final Set<CastlingRight> castlingRights;

    public State(Color side, Set<CastlingRight> castlingRights) {
        this.side = side;
        this.castlingRights = castlingRights;
    }

    public Color side() {
        return side;
    }

    public Set<CastlingRight> castlingRights() {
        return castlingRights;
    }

    public State next(Move move) {
        return new State(side.opposite(), remainingRights(move));
    }

    private Set<CastlingRight> remainingRights(Move move) {
        return castlingRights.stream()
                .filter(right -> !isTouchedBy(right, move))
                .collect(Collectors.toSet());
    }

    private boolean isTouchedBy(CastlingRight right, Move move) {
        return move.from().equals(right.kingFrom())
                || move.from().equals(right.rookFrom())
                || move.to().equals(right.rookFrom());
    }

}
