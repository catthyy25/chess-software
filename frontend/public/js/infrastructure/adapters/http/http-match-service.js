import {jsonFrom, requestTo} from "./request.js";

const request = requestTo("match");
const pathOf = code => `/matches/${encodeURIComponent(code)}`;

export const httpMatchService = {
    create: (playerId, color) => jsonFrom(request("POST", "/matches", {playerId, color})),
    retrieve: code => jsonFrom(request("GET", pathOf(code))),
    join: (code, playerId) => jsonFrom(request("POST", `${pathOf(code)}/players`, {playerId})),
    cancel: (code, playerId, key) => request("DELETE", pathOf(code), {playerId, key}),
    move: (code, playerId, key, move) => request("PUT", `${pathOf(code)}/moves/${move}`, {playerId, key}),
    resign: (code, playerId, key) => request("POST", `${pathOf(code)}/resignation`, {playerId, key}),
    presence: (code, playerId, key) => request("PUT", `${pathOf(code)}/presence`, {playerId, key}),
    history: playerId => jsonFrom(request("GET", `/matches?playerId=${encodeURIComponent(playerId)}`))
};
