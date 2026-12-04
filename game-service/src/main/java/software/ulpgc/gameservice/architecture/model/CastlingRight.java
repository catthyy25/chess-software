package software.ulpgc.gameservice.architecture.model;

import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.Arrays;
import java.util.Optional;

public enum CastlingRight {
    WHITE_KING_SIDE('K', "e1", "g1", "h1", "f1"),
    WHITE_QUEEN_SIDE('Q', "e1", "c1", "a1", "d1"),
    BLACK_KING_SIDE('k', "e8", "g8", "h8", "f8"),
    BLACK_QUEEN_SIDE('q', "e8", "c8", "a8", "d8");

    private final char symbol;
    private final Square kingFrom;
    private final Square kingTo;
    private final Square rookFrom;
    private final Square rookTo;

    CastlingRight(char symbol, String kingFrom, String kingTo, String rookFrom, String rookTo) {
        this.symbol = symbol;
        this.kingFrom = Square.of(kingFrom);
        this.kingTo = Square.of(kingTo);
        this.rookFrom = Square.of(rookFrom);
        this.rookTo = Square.of(rookTo);
    }

    public char symbol() {
        return symbol;
    }

    public Square kingFrom() {
        return kingFrom;
    }

    public Square kingTo() {
        return kingTo;
    }

    public Square rookFrom() {
        return rookFrom;
    }

    public Square rookTo() {
        return rookTo;
    }

    public static Optional<CastlingRight> of(Move move) {
        return Arrays.stream(values())
                .filter(right -> right.kingFrom().equals(move.from())
                        && right.kingTo().equals(move.to()))
                .findFirst();
    }
}