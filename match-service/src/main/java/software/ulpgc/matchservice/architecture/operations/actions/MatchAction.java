package software.ulpgc.matchservice.architecture.operations.actions;

import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.model.Result;
import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Match;

import java.util.Optional;

public interface MatchAction {
    UseCase.Output execute(Match match, UseCase.Input input);
    Optional<Result> resultOf(Match match, Color player);
}
