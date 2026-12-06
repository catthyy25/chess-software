package software.ulpgc.gameservice.architecture.usecases;

import software.ulpgc.gameservice.architecture.UseCase;

public record Response(int status, byte[] result) implements UseCase.Output {

}

