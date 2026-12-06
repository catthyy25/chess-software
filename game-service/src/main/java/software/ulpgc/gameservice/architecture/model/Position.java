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
        return new Position(boardAfter(move), state.next(move, board.pieceAt(move.from())));
    }

    private Board boardAfter(Move move) {
        Board moved = board.move(move.from(), move.to());
        return promoted(castled(enPassantCaptured(moved, move), move), move);
    }

    private Board enPassantCaptured(Board moved, Move move) {
        return isEnPassant(move) ? moved.remove(new Square(move.to().file(), move.from().rank())) : moved;
    }

    private boolean isEnPassant(Move move) {
        return board.pieceAt(move.from()).isPawn() && state.enPassant().filter(move.to()::equals).isPresent();
    }

    private Board castled(Board moved, Move move) {
        return CastlingRight.of(move)
                .filter(right -> state.castlingRights().contains(right))
                .map(right -> moved.move(right.rookFrom(), right.rookTo()))
                .orElse(moved);
    }

    private Board promoted(Board moved, Move move) {
        Piece piece = moved.pieceAt(move.to());
        return piece.isPawn() && move.to().isLastRank() ? moved.place(move.to(), piece.promoted(move.promotion())) : moved;
    }
}
