package software.ulpgc.gameservice.architecture.model;

public record Position(Board board, State state) {

    public Position apply(Move move) {
        return new Position(board.move(move.from(), move.to()), state.next());
    }

}
