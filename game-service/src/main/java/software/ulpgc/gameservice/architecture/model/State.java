package software.ulpgc.gameservice.architecture.model;

import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class State {
    private final Color side;
    private final Set<CastlingRight> castlingRights;
    private final Optional<Square> enPassant;

    public State(Color side, Set<CastlingRight> castlingRights) {
        this(side, castlingRights, Optional.empty());
    }

    public State(Color side, Set<CastlingRight> castlingRights, Optional<Square> enPassant) {
        this.side = side;
        this.castlingRights = castlingRights;
        this.enPassant = enPassant;
    }

    public Color side() { return side; }
    public Set<CastlingRight> castlingRights() { return castlingRights; }
    public Optional<Square> enPassant() { return enPassant; }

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