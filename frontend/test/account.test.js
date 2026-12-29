import assert from "node:assert/strict";
import {test} from "node:test";
import {closeAccountOperation, enterAsGuestOperation, loginOperation} from "../public/js/architecture/operations/account.js";
import {inMemoryPlayers, inMemorySession} from "./doubles.js";

const users = {
    login: async ({password}) => password === "right" ? {id: "1", username: "ana"} : Promise.reject(new Error("Invalid credentials")),
    remove: async (id, password) => password === "right" ? "" : Promise.reject(new Error("Wrong password"))
};

test("A guest is remembered", async () => {
    const session = inMemorySession();
    await enterAsGuestOperation(inMemoryPlayers(), session)();
    assert.equal(session.current().id, "guest-1");
});

test("A failed login remembers nobody", async () => {
    const session = inMemorySession();
    await assert.rejects(loginOperation(users, session)({password: "wrong"}), {message: "Invalid credentials"});
    assert.equal(session.current(), null);
});

test("The session ends only if the account is deleted", async () => {
    const session = inMemorySession({id: "1"});
    await assert.rejects(closeAccountOperation(users, session)({password: "wrong"}));
    assert.equal(session.current().id, "1");
    await closeAccountOperation(users, session)({password: "right"});
    assert.equal(session.current(), null);
});
