package software.ulpgc.matchservice.architecture.operations.actions;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.GameGateway;

public class ResignAction implements MatchAction {
    private final GameGateway games;

    public ResignAction(GameGateway games) {
        this.games = games;
    }

    @Override
    public UseCase.Output execute(Match match, UseCase.Input input) {
        return games.resign(match.gameId(), match.colorOf(input.get("playerId")));
    }
}
