package software.ulpgc.matchservice.architecture.operations.actions;

import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.model.Result;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.GameGateway;

import java.util.Optional;

public class ResignAction implements MatchAction {
    private final GameGateway games;

    public ResignAction(GameGateway games) {
        this.games = games;
    }

    @Override
    public UseCase.Output execute(Match match, UseCase.Input input) {
        return games.resign(match.gameId(), match.colorOf(input.get("playerId")));
    }

    @Override
    public Optional<Result> resultOf(Match match, Color player) {
        return Optional.of(new Result(player.rival(), "resignation"));
    }
}
