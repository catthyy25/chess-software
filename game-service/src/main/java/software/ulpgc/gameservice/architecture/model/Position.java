package software.ulpgc.gameservice.architecture.model;

import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.Set;

public record Position(Board board, State state) {

    public static Position initial() {
        return new Position(Board.initial(), new State(Color.White, Set.of(CastlingRight.values())));
    }

    public Position apply(Move move) {
        return new Position(boardAfter(move), state.next(move));
    }

    private Board boardAfter(Move move) {
        return promoted(castled(board.move(move.from(), move.to()), move), move.to());
    }

    private Board castled(Board moved, Move move) {
        return CastlingRight.of(move)
                .filter(right -> state.castlingRights().contains(right))
                .map(right -> moved.move(right.rookFrom(), right.rookTo()))
                .orElse(moved);
    }

    private Board promoted(Board moved, Square to) {
        Piece piece = moved.pieceAt(to);
        return piece.isPawn() && to.isLastRank() ? moved.place(to, piece.promoted()) : moved;
    }
}