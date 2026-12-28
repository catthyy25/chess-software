package software.ulpgc.matchservice.architecture.operations.actions;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.GameGateway;

public class MoveAction implements MatchAction {
    private final GameGateway games;

    public MoveAction(GameGateway games) {
        this.games = games;
    }

    @Override
    public UseCase.Output execute(Match match, UseCase.Input input) {
        return games.move(match.gameId(), input.get("move"), match.colorOf(input.get("playerId")));
    }
}
