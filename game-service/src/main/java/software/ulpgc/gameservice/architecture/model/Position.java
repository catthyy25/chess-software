package software.ulpgc.gameservice.architecture.model;

import software.ulpgc.gameservice.architecture.model.board.Color;

import java.util.Set;

public record Position(Board board, State state) {

    public Position apply(Move move) {
        return new Position(boardAfter(move), state.next(move));
    }

    private Board boardAfter(Move move){
        Board moved = board.move(move.from(), move.to());
        return CastlingRight.of(move)
                .filter(right -> state.castlingRights().contains(right))
                .map(right -> moved.move(right.rookFrom(), right.rookTo()))
                .orElse(moved);
    }

    public static Position initial() {
        return new Position(Board.initial(), new State(Color.White, Set.of(CastlingRight.values())));
    }

}
