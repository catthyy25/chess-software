import assert from "node:assert/strict";
import {test} from "node:test";
import {isPromotion} from "../public/js/architecture/model/promotion.js";
import {positionsOf} from "../public/js/architecture/model/fen.js";
import {readGameOperation} from "../public/js/architecture/operations/read-game.js";
import {AFTER_E4, inMemoryGames} from "./doubles.js";

test("A game tells its turn, moves and legal moves", async () => {
    const game = await readGameOperation(inMemoryGames())("game-1", AFTER_E4);
    assert.equal(game.side, "Black");
    assert.deepEqual(game.moves, ["e2e4"]);
    assert.deepEqual(game.legalMoves, ["e2e4"]);
    assert.equal(game.isFinished, false);
});

test("Who resigns is the loser", async () => {
    const game = await readGameOperation(inMemoryGames("", "resignation"))("game-1", `${AFTER_E4}\n0-1`);
    assert.equal(game.isFinished, true);
    assert.equal(game.loser, "White");
});

test("In checkmate the king to move is attacked and loses", async () => {
    const game = await readGameOperation(inMemoryGames("", "checkmate"))("game-1", AFTER_E4);
    assert.equal(game.isInCheck, true);
    assert.equal(game.loser, "Black");
    assert.equal(game.king, 4);
});

test("Only a pawn on the last rank promotes", () => {
    const [{symbols}] = positionsOf("8/P7/8/8/8/8/8/R7 w - - 0 1");
    assert.equal(isPromotion(symbols, "a7", "a8"), true);
    assert.equal(isPromotion(symbols, "a1", "a8"), false);
});
