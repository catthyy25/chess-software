package software.ulpgc.matchservice.architecture.exceptions;

public class GameServiceException extends RuntimeException {
    public GameServiceException(String message) {
        super(message);
    }
}
