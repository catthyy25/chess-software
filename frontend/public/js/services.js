import {findPlayerOperation} from "./architecture/operations/find-player.js";
import {gameService, matchService, playerService, sessionStore, userService} from "./architecture/ports/ports.js";
import {httpGameService} from "./infrastructure/adapters/http/http-game-service.js";
import {httpMatchService} from "./infrastructure/adapters/http/http-match-service.js";
import {httpPlayerService} from "./infrastructure/adapters/http/http-player-service.js";
import {httpUserService} from "./infrastructure/adapters/http/http-user-service.js";
import {browserSessionStore} from "./infrastructure/adapters/storage/browser-session-store.js";

export const games = gameService(httpGameService);
export const matches = matchService(httpMatchService);
export const players = playerService(httpPlayerService);
export const users = userService(httpUserService);
export const session = sessionStore(browserSessionStore);
export const findPlayer = findPlayerOperation(players);
