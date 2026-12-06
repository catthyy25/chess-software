package software.ulpgc.gameservice.infrastructure.adapters.serialization;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Square;
import software.ulpgc.gameservice.architecture.ports.serialization.BoardSerializer;

import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class FenBoardSerializer implements BoardSerializer {
    private static final Pattern EMPTY_SQUARES = Pattern.compile("1+");

    @Override
    public String serialize(Board board) {
        return IntStream.iterate(7, rank -> rank >= 0, rank -> rank - 1)
                .mapToObj(rank -> rankOf(board, rank))
                .collect(Collectors.joining("/"));
    }

    private String rankOf(Board board, int rank) {
        String squares = IntStream.range(0, 8)
                .mapToObj(file -> symbolAt(board, Square.of(file, rank)))
                .collect(Collectors.joining());
        return EMPTY_SQUARES.matcher(squares).replaceAll(empties -> String.valueOf(empties.group().length()));
    }

    private String symbolAt(Board board, Square square) {
        Piece piece = board.pieceAt(square);
        return piece == null ? "1" : String.valueOf(piece.symbol());
    }
}
