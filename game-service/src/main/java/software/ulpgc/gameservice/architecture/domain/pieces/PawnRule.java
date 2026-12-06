package software.ulpgc.gameservice.architecture.domain.pieces;

import software.ulpgc.gameservice.architecture.model.Board;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.board.Piece;
import software.ulpgc.gameservice.architecture.model.board.Rank;
import software.ulpgc.gameservice.architecture.model.board.Square;

public class PawnRule implements Rule {
    @Override
    public boolean allows(Board board, Move move) {
        int forward = directionOf(board.pieceAt(move.from()));
        return isStep(board, move, forward)
                || isDoubleStep(board, move, forward)
                || isCapture(board, move, forward);
    }

    private boolean isStep(Board board, Move move, int forward) {
        return move.fileDistance() == 0 && move.rankAdvance() == forward && board.isEmpty(move.to());
    }

    private boolean isDoubleStep(Board board, Move move, int forward) {
        return move.fileDistance() == 0 && move.rankAdvance() == 2 * forward
                && isOnStartingRank(move.from(), forward)
                && board.isPathClear(move.from(), move.to()) && board.isEmpty(move.to());
    }

    private boolean isCapture(Board board, Move move, int forward) {
        return move.fileDistance() == 1 && move.rankAdvance() == forward && !board.isEmpty(move.to());
    }

    private int directionOf(Piece pawn) {
        return pawn.isWhite() ? 1 : -1;
    }

    private boolean isOnStartingRank(Square square, int forward) {
        return square.rank() == (forward == 1 ? Rank.TWO : Rank.SEVEN);
    }

}
