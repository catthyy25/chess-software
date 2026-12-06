package software.ulpgc.gameservice.architecture.domain.pieces;

import software.ulpgc.gameservice.architecture.model.board.Piece;

import java.util.Map;

public class PieceRule {
    private final Map<Character, Rule> rules = Map.of(
            'p', new PawnRule(),
            'n', new KnightRule(),
            'b', new BishopRule(),
            'r', new RookRule(),
            'q', new QueenRule(new RookRule(), new BishopRule()),
            'k', new KingRule()
    );

    public Rule of(Piece piece) {
        return rules.get(Character.toLowerCase(piece.symbol()));
    }
}
