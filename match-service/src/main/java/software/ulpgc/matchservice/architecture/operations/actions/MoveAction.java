package software.ulpgc.matchservice.architecture.operations.actions;

import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.model.Result;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.GameGateway;

import java.util.List;
import java.util.Optional;

public class MoveAction implements MatchAction {
    private static final List<String> DRAWS = List.of("stalemate", "insufficient material");
    private final GameGateway games;

    public MoveAction(GameGateway games) {
        this.games = games;
    }

    @Override
    public UseCase.Output execute(Match match, UseCase.Input input) {
        return games.move(match.gameId(), input.get("move"), match.colorOf(input.get("playerId")));
    }

    @Override
    public Optional<Result> resultOf(Match match, Color player) {
        String status = games.status(match.gameId());
        if (status.equals("checkmate")) return Optional.of(new Result(player, status));
        return DRAWS.contains(status) ? Optional.of(new Result(null, status)) : Optional.empty();
    }
}
