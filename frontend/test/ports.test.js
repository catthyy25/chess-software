import assert from "node:assert/strict";
import {test} from "node:test";
import {gameService, keyStore, matchService, playerService, sessionStore, userService} from "../public/js/architecture/ports/ports.js";
import {httpGameServiceAt} from "../public/js/infrastructure/adapters/http/http-game-service.js";
import {httpMatchService} from "../public/js/infrastructure/adapters/http/http-match-service.js";
import {httpPlayerService} from "../public/js/infrastructure/adapters/http/http-player-service.js";
import {httpUserService} from "../public/js/infrastructure/adapters/http/http-user-service.js";
import {inMemoryGames, inMemoryKeys, inMemoryMatches, inMemoryPlayers, inMemorySession} from "./doubles.js";

test("The HTTP adapters fulfil their ports", () => {
    assert.doesNotThrow(() => gameService(httpGameServiceAt("/games")));
    assert.equal(matchService(httpMatchService), httpMatchService);
    assert.equal(playerService(httpPlayerService), httpPlayerService);
    assert.equal(userService(httpUserService), httpUserService);
});

test("The test doubles fulfil the same ports", () => {
    assert.doesNotThrow(() => gameService(inMemoryGames()));
    assert.doesNotThrow(() => matchService(inMemoryMatches()));
    assert.doesNotThrow(() => playerService(inMemoryPlayers()));
    assert.doesNotThrow(() => sessionStore(inMemorySession()));
    assert.doesNotThrow(() => keyStore(inMemoryKeys()));
});

test("An incomplete adapter is rejected", () => {
    assert.throws(() => playerService({retrieve: () => null}), {message: "PlayerService needs: createGuest"});
});
