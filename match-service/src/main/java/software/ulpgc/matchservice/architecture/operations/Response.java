package software.ulpgc.matchservice.architecture.operations;

import software.ulpgc.matchservice.architecture.UseCase;

public record Response(int status, byte[] result) implements UseCase.Output {
}
