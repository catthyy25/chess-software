package software.ulpgc.playerservice.architecture.usecases;

import software.ulpgc.playerservice.architecture.UseCase;

public record Response(int status, byte[] result) implements UseCase.Output {
}