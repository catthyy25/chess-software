package software.ulpgc.gameservice.architecture.operations;

import software.ulpgc.gameservice.architecture.UseCase;

public record Response(int status, byte[] result) implements UseCase.Output {

}

