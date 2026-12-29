import {requestTo} from "./request.js";

const request = requestTo("game");

export const httpGameServiceAt = path => {
    const pathOf = id => `${path}/${encodeURIComponent(id)}`;
    return {
        create: () => request("POST", path),
        retrieve: id => request("GET", pathOf(id)),
        status: id => request("GET", `${pathOf(id)}/status`),
        legalMoves: async id => (await request("GET", `${pathOf(id)}/moves`)).split("\n"),
        move: (id, move) => request("PUT", `${pathOf(id)}/${move}`),
        resign: id => request("POST", `${pathOf(id)}/resignation`)
    };
};
