package software.ulpgc.gameservice.infrastructure.adapters.deserialization;

import software.ulpgc.gameservice.architecture.model.CastlingRight;
import software.ulpgc.gameservice.architecture.model.State;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Square;
import software.ulpgc.gameservice.architecture.ports.deserialization.StateDeserializer;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class FenStateDeserializer implements StateDeserializer {

    @Override
    public State deserialize(String value) {
        String[] fields = value.split(" ");
        return new State(sideOf(fields[1]), castlingRightsOf(fields[2]), enPassantOf(fields[3]));
    }

    private Optional<Square> enPassantOf(String field) {
        return field.equals("-") ? Optional.empty() : Optional.of(Square.of(field));
    }

    private Color sideOf(String symbol) {
        return symbol.equals("w") ? Color.White : Color.Black;
    }

    private Set<CastlingRight> castlingRightsOf(String symbols) {
        return symbols.chars()
                .mapToObj(c -> (char) c)
                .filter(c -> c != '-')
                .map(this::castlingRightOf)
                .collect(Collectors.toSet());
    }

    private CastlingRight castlingRightOf(char symbol) {
        return Arrays.stream(CastlingRight.values())
                .filter(right -> right.symbol() == symbol)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid castling symbol: " + symbol));
    }
}