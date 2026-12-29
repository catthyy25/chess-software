import assert from "node:assert/strict";
import {test} from "node:test";
import {findPlayerOperation} from "../public/js/architecture/operations/find-player.js";
import {retrieveHistoryOperation} from "../public/js/architecture/operations/retrieve-history.js";
import {inMemoryMatches, inMemoryPlayers, inMemorySession} from "./doubles.js";

const ended = (code, winner) => ({code, white: "p1", black: "p2", gameId: "g", result: {winner, reason: "checkmate"}, endedAt: "2026-12-29T00:00:00Z"});
const findPlayer = findPlayerOperation(inMemoryPlayers({id: "p2", name: "leo", avatar: "default.png"}));
const historyOf = (user, ...matches) => retrieveHistoryOperation(inMemoryMatches(...matches), inMemorySession(user), findPlayer)();

test("The history tells the rival and the outcome", async () => {
    const [won, lost, draw] = await historyOf({playerId: "p1"}, ended("1", "White"), ended("2", "Black"), ended("3"));
    assert.deepEqual([won.outcome, lost.outcome, draw.outcome], ["Won", "Lost", "Draw"]);
    assert.deepEqual(won.rival, {name: "leo", avatar: "pawn"});
});

test("Nobody has no history", async () => {
    assert.deepEqual(await historyOf(null, ended("1", "White")), []);
});
