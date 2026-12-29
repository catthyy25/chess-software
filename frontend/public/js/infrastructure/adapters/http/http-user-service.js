import {jsonFrom, requestTo} from "./request.js";

const request = requestTo("register");
const requestLogin = requestTo("login");
const pathOf = id => `/users/${encodeURIComponent(id)}`;

export const httpUserService = {
    register: user => jsonFrom(request("POST", "/users", user)),
    login: credentials => jsonFrom(requestLogin("POST", "/login", credentials)),
    update: (id, user) => jsonFrom(request("PUT", pathOf(id), user)),
    remove: (id, password) => request("DELETE", pathOf(id), {password})
};
