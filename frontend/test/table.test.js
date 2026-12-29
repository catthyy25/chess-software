import assert from "node:assert/strict";
import {test} from "node:test";
import {openLocalTableOperation, openMatchTableOperation} from "../public/js/architecture/operations/open-table.js";
import {inMemoryGames, inMemoryKeys, inMemoryMatches, inMemorySession} from "./doubles.js";

const matches = inMemoryMatches({code: "222222", white: "p1", black: "p2", gameId: "game-1"});
const openAs = id => openMatchTableOperation(inMemoryGames(), matches, inMemorySession({id}), inMemoryKeys({"222222p2": "key-2"}))("222222");

test("Each player only moves their own color", async () => {
    const table = await openAs("p2");
    assert.equal(table.color, "Black");
    assert.equal(table.canMove("Black"), true);
    assert.equal(table.canMove("White"), false);
    assert.equal(await table.move("e7e5"), "222222 p2 key-2 e7e5");
});

test("Someone who only watches cannot move or resign", async () => {
    const table = await openAs("viewer");
    assert.equal(table.color, null);
    assert.equal(table.canMove("White") || table.canMove("Black"), false);
    assert.equal(table.canResign, false);
});

test("A table tells if the friend is connected", async () => {
    assert.equal(await (await openAs("p2")).isFriendConnected(), true);
    assert.equal(await (await openAs("p1")).isFriendConnected(), false);
    assert.equal(await (await openAs("viewer")).isFriendConnected(), true);
});

test("On one computer both colors move", async () => {
    const table = openLocalTableOperation(inMemoryGames())("game-1");
    assert.equal(table.canMove("White") && table.canMove("Black"), true);
    assert.equal(await table.move("e2e4"), "game-1 e2e4");
});
