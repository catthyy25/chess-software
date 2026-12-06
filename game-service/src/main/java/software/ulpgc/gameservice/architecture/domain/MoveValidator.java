package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.State;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Piece;

import java.util.Map;

public class MoveValidator {
    private final Map<Character, Rule> rules = Map.of(
            'p', new PawnRule(),
            'n', new KnightRule(),
            'b', new BishopRule(),
            'r', new RookRule(),
            'q', new QueenRule(new RookRule(), new BishopRule()),
            'k', new KingRule()
    );
    private final CastlingRule castling = new CastlingRule();
    private final EnPassantRule enPassant = new EnPassantRule();

    public void validate(Position position, Move move) throws MoveException {
        Board board = position.board();
        Piece piece = board.pieceAt(move.from());
        if (piece == null) throw new MoveException("No hay ninguna pieza en la casilla de origen");
        if (!isTurnOf(piece, position.state())) throw new MoveException("No es tu turno");
        if (capturesOwnPiece(board, move, piece)) throw new MoveException("No puedes capturar una pieza tuya");
        if (!ruleFor(piece).allows(board, move) && !castling.allows(position, move) && !enPassant.allows(position, move))
            throw new MoveException("Movimiento no permitido para " + piece);
    }

    private Rule ruleFor(Piece piece) {
        return rules.get(Character.toLowerCase(piece.symbol()));
    }

    private boolean capturesOwnPiece(Board board, Move move, Piece piece) {
        Piece target = board.pieceAt(move.to());
        return target != null && target.isWhite() == piece.isWhite();
    }

    private boolean isTurnOf(Piece piece, State state) {
        return piece.isWhite() == (state.side() == Color.White);
    }
}
