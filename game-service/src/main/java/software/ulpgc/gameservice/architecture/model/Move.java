package software.ulpgc.gameservice.architecture.model;

import software.ulpgc.gameservice.architecture.model.board.Square;

public record Move(Square from, Square to, char promotion) {

    public Move(Square from, Square to) {
        this(from, to, 'q');
    }

    public int fileDistance() {
        return Math.abs(from.file().ordinal() - to.file().ordinal());
    }

    public int rankDistance() {
        return Math.abs(from.rank().ordinal() - to.rank().ordinal());
    }

    public int rankAdvance() {
        return to.rank().ordinal() - from.rank().ordinal();
    }
}
