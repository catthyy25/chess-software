package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.domain.pieces.PieceRule;
import software.ulpgc.gameservice.architecture.domain.special.CastlingRule;
import software.ulpgc.gameservice.architecture.domain.special.EnPassantRule;
import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.State;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;

public class MoveValidator {
    private final PieceRule rules = new PieceRule();
    private final EnPassantRule enPassant = new EnPassantRule();
    private final CheckDetector check = new CheckDetector(rules);
    private final CastlingRule castling = new CastlingRule(check);

    public void validate(Position position, Move move) throws MoveException {
        Board board = position.board();
        Piece piece = board.pieceAt(move.from());
        if (piece == null) throw new MoveException("There is no piece on the origin square");
        if (!isTurnOf(piece, position.state())) throw new MoveException("It is not your turn");
        if (capturesOwnPiece(board, move, piece)) throw new MoveException("You cannot capture your own piece");
        if (!isAllowed(position, move, piece)) throw new MoveException("Move not allowed for " + piece);
        if (leavesKingInCheck(position, move)) throw new MoveException("You cannot leave your king in check");
    }

    private boolean isAllowed(Position position, Move move, Piece piece) {
        return rules.of(piece).allows(position.board(), move)
                || castling.allows(position, move)
                || enPassant.allows(position, move);
    }

    private boolean leavesKingInCheck(Position position, Move move) {
        return check.isInCheck(position.apply(move).board(), position.state().side());
    }

    private boolean capturesOwnPiece(Board board, Move move, Piece piece) {
        Piece target = board.pieceAt(move.to());
        return target != null && target.isWhite() == piece.isWhite();
    }

    private boolean isTurnOf(Piece piece, State state) {
        return piece.isWhite() == (state.side() == Color.White);
    }
}