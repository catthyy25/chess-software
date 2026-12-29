import assert from "node:assert/strict";
import {test} from "node:test";
import {positionsOf} from "../public/js/architecture/model/fen.js";
import {replayOf} from "../public/js/architecture/model/replay.js";
import {AFTER_E4} from "./doubles.js";

const positions = positionsOf(AFTER_E4);

test("A replay starts at the last position", () => {
    const {index, total, symbols} = replayOf(positions);
    assert.deepEqual([index, total], [1, 1]);
    assert.equal(symbols, positions[1].symbols);
});

test("A replay goes back and forward", () => {
    const start = replayOf(positions).previous();
    assert.equal(start.symbols, positions[0].symbols);
    assert.equal(start.next().index, 1);
    assert.equal(start.last().index, 1);
    assert.equal(start.last().first().index, 0);
});

test("A replay never leaves the game", () => {
    assert.equal(replayOf(positions).next().index, 1);
    assert.equal(replayOf(positions, 0).previous().index, 0);
});
