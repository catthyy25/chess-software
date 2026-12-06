package software.ulpgc.gameservice.architecture.domain.special;

import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.board.Piece;

public class EnPassantRule {
    public boolean allows(Position position, Move move) {
        Piece piece = position.board().pieceAt(move.from());
        return piece.isPawn()
                && move.fileDistance() == 1
                && move.rankAdvance() == (piece.isWhite() ? 1 : -1)
                && position.state().enPassant().filter(move.to()::equals).isPresent();
    }
}