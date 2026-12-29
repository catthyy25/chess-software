import {jsonFrom, requestTo} from "./request.js";

const request = requestTo("match");
const pathOf = code => `/matches/${encodeURIComponent(code)}`;

export const httpMatchService = {
    create: (playerId, color) => jsonFrom(request("POST", "/matches", {playerId, color})),
    retrieve: code => jsonFrom(request("GET", pathOf(code))),
    join: (code, playerId) => jsonFrom(request("POST", `${pathOf(code)}/players`, {playerId})),
    cancel: (code, playerId) => request("DELETE", pathOf(code), {playerId}),
    move: (code, playerId, move) => request("PUT", `${pathOf(code)}/moves/${move}`, {playerId}),
    resign: (code, playerId) => request("POST", `${pathOf(code)}/resignation`, {playerId}),
    history: playerId => jsonFrom(request("GET", `/matches?playerId=${encodeURIComponent(playerId)}`))
};
