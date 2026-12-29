package software.ulpgc.gameservice.architecture.model;

import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public record State(Color side, Set<CastlingRight> castlingRights, Optional<Square> enPassant) {

    public static State initial() {
        return new State(Color.White, Set.of(CastlingRight.values()), Optional.empty());
    }

    public State next(Move move, Piece piece) {
        return new State(side.opposite(), remainingRights(move), enPassantAfter(move, piece));
    }

    private Optional<Square> enPassantAfter(Move move, Piece piece) {
        return piece.isPawn() && move.rankDistance() == 2
                ? Optional.of(Square.towards(move.from(), move.to()))
                : Optional.empty();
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