package software.ulpgc.registerservice.architecture.operations;

import software.ulpgc.registerservice.architecture.UseCase;

public record Response(int status, byte[] result) implements UseCase.Output {
}
