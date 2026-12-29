import {port} from "./port.js";

export const gameService = port("GameService", ["create", "retrieve", "status", "legalMoves", "move", "resign"]);
export const matchService = port("MatchService", ["create", "retrieve", "join", "cancel", "move", "resign", "presence", "history"]);
export const playerService = port("PlayerService", ["createGuest", "retrieve"]);
export const userService = port("UserService", ["register", "login", "update", "remove"]);
export const keyStore = port("KeyStore", ["keyOf", "remember"]);
export const sessionStore = port("SessionStore", ["current", "remember", "forget"]);
