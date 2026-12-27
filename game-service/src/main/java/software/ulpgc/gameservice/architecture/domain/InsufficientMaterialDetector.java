package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.board.Piece;

import java.util.List;

public class InsufficientMaterialDetector {

    public boolean isInsufficient(Board board) {
        List<Piece> pieces = piecesWithoutKings(board);
        return pieces.isEmpty() || pieces.size() == 1 && isMinor(pieces.getFirst());
    }

    private List<Piece> piecesWithoutKings(Board board) {
        return board.pieces().values().stream()
                .filter(piece -> !piece.isKing())
                .toList();
    }

    private boolean isMinor(Piece piece) {
        return piece.isKnight() || piece.isBishop();
    }
}
