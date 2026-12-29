import {kingOf, loserOf, positionsOf} from "../model/fen.js";
import {movesOf} from "../model/moves.js";
import {isFinished, isInCheck} from "../model/status.js";

export const readGameOperation = games => async (id, text) => {
    const positions = positionsOf(text);
    const {symbols, side} = positions.at(-1);
    const status = await games.status(id);
    return {
        positions,
        symbols,
        side,
        status,
        moves: movesOf(positions),
        legalMoves: await games.legalMoves(id),
        king: kingOf(symbols, side),
        isInCheck: isInCheck(status),
        isFinished: isFinished(status),
        loser: loserOf(text)
    };
};
