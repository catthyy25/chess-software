package software.ulpgc.gameservice.infrastructure.adapters.serialization;

import software.ulpgc.gameservice.architecture.model.CastlingRight;
import software.ulpgc.gameservice.architecture.model.State;
import software.ulpgc.gameservice.architecture.model.board.Color;
import software.ulpgc.gameservice.architecture.model.board.Square;
import software.ulpgc.gameservice.architecture.ports.serialization.StateSerializer;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class FenStateSerializer implements StateSerializer {
    @Override
    public String serialize(State state) {
        return sideOf(state.side()) + " " + castlingRightsOf(state.castlingRights()) + " " + enPassantOf(state);
    }

    private String enPassantOf(State state) {
        return state.enPassant().map(Square::name).orElse("-");
    }

    private String sideOf(Color side) {
        return side == Color.White ? "w" : "b";
    }

    private String castlingRightsOf(Set<CastlingRight> rights) {
        String symbols = Arrays.stream(CastlingRight.values())
                .filter(rights::contains)
                .map(right -> String.valueOf(right.symbol()))
                .collect(Collectors.joining());
        return symbols.isEmpty() ? "-" : symbols;
    }

}
