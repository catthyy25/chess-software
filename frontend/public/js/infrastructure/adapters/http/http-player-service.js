import {jsonFrom, requestTo} from "./request.js";

const request = requestTo("player");

export const httpPlayerService = {
    createGuest: () => jsonFrom(request("POST", "/players/guest")),
    retrieve: id => jsonFrom(request("GET", `/players/${encodeURIComponent(id)}`))
};
