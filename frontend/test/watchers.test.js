import assert from "node:assert/strict";
import {test} from "node:test";
import {watchFriend, watchGame} from "../public/js/infrastructure/adapters/ui/watchers.js";

const finished = () => true;
const playing = () => false;

test("Losing the server shows a notice and recovering it clears the notice", async () => {
    const notice = {textContent: ""};
    await watchGame(async () => { throw new Error("Server down"); }, notice, finished);
    assert.equal(notice.textContent, "Connection lost. Trying again...");
    await watchGame(async () => {}, notice, finished);
    assert.equal(notice.textContent, "");
});

test("A disconnected friend is announced and checked again until coming back", async context => {
    context.mock.timers.enable({apis: ["setTimeout"]});
    const notice = {textContent: ""};
    const answers = [false, true];
    await watchFriend(async () => answers.shift(), notice, playing);
    assert.equal(notice.textContent, "Your friend is disconnected");
    context.mock.timers.tick(5000);
    await new Promise(setImmediate);
    assert.equal(notice.textContent, "");
});

test("A finished game does not ask for the friend", async () => {
    const notice = {textContent: "Your friend is disconnected"};
    await watchFriend(() => assert.fail(), notice, finished);
    assert.equal(notice.textContent, "");
});
