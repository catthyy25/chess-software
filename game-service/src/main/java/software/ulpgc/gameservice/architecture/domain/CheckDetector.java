package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.domain.pieces.PieceRule;
import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Square;

public class CheckDetector {
    private final PieceRule rules;

    public CheckDetector(PieceRule rules) {
        this.rules = rules;
    }

    public boolean isInCheck(Board board, Color color) {
        return board.kingOf(color).filter(king -> isAttacked(board, king, color)).isPresent();
    }

    private boolean isAttacked(Board board, Square king, Color color) {
        return board.pieces().entrySet().stream()
                .filter(entry -> entry.getValue().isWhite() != (color == Color.White))
                .anyMatch(entry -> rules.of(entry.getValue()).allows(board, new Move(entry.getKey(), king)));
    }
}