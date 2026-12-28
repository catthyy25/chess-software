package software.ulpgc.matchservice.architecture.operations.actions;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Match;

public interface MatchAction {
    UseCase.Output execute(Match match, UseCase.Input input);
}
