package software.ulpgc.gameservice.architecture.model;

import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record Board(Map<Square, Piece> pieces) {

    public static Board initial() {
        return new Board(InitialBoard.pieces());
    }

    public Board move(Square from, Square to) {
        Map<Square, Piece> newPieces = new HashMap<>(this.pieces);
        Piece movingPiece = newPieces.remove(from);
        newPieces.put(to, movingPiece);
        return new Board(Map.copyOf(newPieces));
    }

    public Board remove(Square square) {
        Map<Square, Piece> newPieces = new HashMap<>(this.pieces);
        newPieces.remove(square);
        return new Board(Map.copyOf(newPieces));
    }

    public boolean isPathClear(Square from, Square to) {
        Square next = Square.towards(from, to);
        return next.equals(to) || (isEmpty(next) && isPathClear(next, to));
    }

    public boolean isEmpty(Square square) {
        return !pieces.containsKey(square);
    }

    public Piece pieceAt(Square square) {
        return pieces.get(square);
    }

    public Board place(Square square, Piece piece) {
        Map<Square, Piece> newPieces = new HashMap<>(this.pieces);
        newPieces.put(square, piece);
        return new Board(Map.copyOf(newPieces));
    }

    public Optional<Square> kingOf(Color color) {
        return pieces.entrySet().stream()
                .filter(entry -> entry.getValue().isKing())
                .filter(entry -> entry.getValue().isWhite() == (color == Color.White))
                .map(Map.Entry::getKey)
                .findFirst();
    }

}
