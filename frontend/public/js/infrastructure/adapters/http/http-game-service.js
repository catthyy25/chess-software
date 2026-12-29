import {requestTo} from "./request.js";

const request = requestTo("game");
const pathOf = id => `/games/${encodeURIComponent(id)}`;

export const httpGameService = {
    create: () => request("POST", "/games"),
    retrieve: id => request("GET", pathOf(id)),
    status: id => request("GET", `${pathOf(id)}/status`),
    legalMoves: async id => (await request("GET", `${pathOf(id)}/moves`)).split("\n"),
    move: (id, move) => request("PUT", `${pathOf(id)}/${move}`),
    resign: id => request("POST", `${pathOf(id)}/resignation`)
};
