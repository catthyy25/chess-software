package software.ulpgc.gameservice.architecture.domain;

import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.model.Position;

import java.util.Set;

public class StatusDetector {
    private static final Set<String> IN_PLAY = Set.of("playing", "check");
    private final CheckDetector check;
    private final CheckmateDetector checkmate;
    private final StalemateDetector stalemate;
    private final InsufficientMaterialDetector material;

    public StatusDetector(CheckDetector check, LegalMoveDetector legalMoves) {
        this.check = check;
        this.checkmate = new CheckmateDetector(check, legalMoves);
        this.stalemate = new StalemateDetector(check, legalMoves);
        this.material = new InsufficientMaterialDetector();
    }

    public boolean isFinished(Game game) {
        return !IN_PLAY.contains(statusOf(game));
    }

    public String statusOf(Game game) {
        return game.resigned().isPresent() ? "resignation" : statusOf(game.last());
    }

    private String statusOf(Position position) {
        if (checkmate.isCheckmate(position)) return "checkmate";
        if (stalemate.isStalemate(position)) return "stalemate";
        if (material.isInsufficient(position.board())) return "insufficient material";
        if (check.isInCheck(position.board(), position.state().side())) return "check";
        return "playing";
    }
}
