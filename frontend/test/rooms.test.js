import assert from "node:assert/strict";
import {test} from "node:test";
import {findPlayerOperation} from "../public/js/architecture/operations/find-player.js";
import {cancelRoomOperation, checkRoomOperation, createRoomOperation, findRivalOperation, joinRoomOperation, watchGameOperation} from "../public/js/architecture/operations/rooms.js";
import {inMemoryKeys, inMemoryMatches, inMemoryPlayers, inMemorySession} from "./doubles.js";

const waiting = {code: "111111", white: "p1"};
const started = {code: "222222", white: "p1", black: "p2", gameId: "game-1"};
const matches = inMemoryMatches(waiting, started);
const findPlayer = findPlayerOperation(inMemoryPlayers({id: "p1", name: "ana", avatar: "queen"}));
const session = inMemorySession({id: "user-1", playerId: "p1"});

test("A room is created with the player, not with the user", async () => {
    assert.equal((await createRoomOperation(matches, session, inMemoryKeys())({color: "White"})).white, "p1");
});

test("A guest joins with their own id and the code can have a space", async () => {
    const join = joinRoomOperation(matches, inMemorySession({id: "guest-1"}), inMemoryKeys());
    assert.deepEqual(await join({code: "111 111"}), {code: "111111", player: "guest-1", key: "key-2"});
});

test("The key of a room is kept and used to cancel it", async () => {
    const keys = inMemoryKeys();
    const {code} = await createRoomOperation(matches, session, keys)({color: "White"});
    assert.equal(await cancelRoomOperation(matches, session, keys)(code), "123456 p1 key-1");
});

test("A room is ready when the game exists", async () => {
    assert.deepEqual(await checkRoomOperation(matches, session)("111111"), {color: "White", isReady: false});
    assert.deepEqual(await checkRoomOperation(matches, session)("222222"), {color: "White", isReady: true});
});

test("The rival is shown only while waiting", async () => {
    const findRival = findRivalOperation(matches, findPlayer);
    assert.deepEqual(await findRival("111 111"), {name: "ana", avatar: "queen", yourColor: "Black"});
    assert.equal(await findRival("222222"), null);
    assert.equal(await findRival("999999"), null);
    assert.equal(await findRival("111"), null);
});

test("Only a started game can be watched", async () => {
    const watch = watchGameOperation(matches);
    assert.equal((await watch({code: "222 222"})).code, "222222");
    await assert.rejects(watch({code: "111111"}), {message: "This game has not started yet"});
    await assert.rejects(watch({code: "999999"}), {message: "Match not found"});
});
