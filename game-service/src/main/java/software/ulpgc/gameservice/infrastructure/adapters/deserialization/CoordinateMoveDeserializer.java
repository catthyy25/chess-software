package software.ulpgc.gameservice.infrastructure.adapters.deserialization;

import software.ulpgc.gameservice.architecture.exceptions.MoveException;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.board.Square;
import software.ulpgc.gameservice.architecture.ports.deserialization.MoveDeserializer;

import java.util.regex.Pattern;

public class CoordinateMoveDeserializer implements MoveDeserializer {
    private static final Pattern FORMAT = Pattern.compile("[a-h][1-8][a-h][1-8][qrbn]?");

    @Override
    public Move deserialize(String value) throws MoveException {
        if (!FORMAT.matcher(value).matches()) throw new MoveException("Formato de movimiento no válido: " + value);
        return value.length() == 5
                ? new Move(squareIn(value, 0), squareIn(value, 2), value.charAt(4))
                : new Move(squareIn(value, 0), squareIn(value, 2));
    }

    private Square squareIn(String value, int index) {
        return Square.of(value.substring(index, index + 2));
    }
}
