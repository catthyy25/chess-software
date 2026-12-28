const requestTo = service => async (method, path, body) => {
    const response = await fetch(path, {method, body: body && JSON.stringify(body)});
    const text = await response.text();
    if (response.status === 503) throw new Error(text);
    if (response.status >= 500) throw new Error(`The ${service} service is not available`);
    if (!response.ok) throw new Error(text);
    return text;
};

const requestGame = requestTo("game");
const requestPlayer = requestTo("player");
const requestRegister = requestTo("register");
const requestLogin = requestTo("login");
const requestMatch = requestTo("match");
const pathOf = id => `/games/${encodeURIComponent(id)}`;
const matchPathOf = code => `/matches/${encodeURIComponent(code)}`;

export const createGame = () => requestGame("POST", "/games");
export const retrieveGame = id => requestGame("GET", pathOf(id));
export const retrieveStatus = id => requestGame("GET", `${pathOf(id)}/status`);
export const retrieveMoves = async id => (await requestGame("GET", `${pathOf(id)}/moves`)).split("\n");
export const sendMove = (id, move) => requestGame("PUT", `${pathOf(id)}/${move}`);
export const resignGame = id => requestGame("POST", `${pathOf(id)}/resignation`);
export const createGuest = async () => JSON.parse(await requestPlayer("POST", "/players/guest"));
export const retrievePlayer = async id => JSON.parse(await requestPlayer("GET", `/players/${encodeURIComponent(id)}`));
export const registerUser = async user => JSON.parse(await requestRegister("POST", "/users", user));
export const updateUser = async (id, user) => JSON.parse(await requestRegister("PUT", `/users/${encodeURIComponent(id)}`, user));
export const deleteUser = (id, password) => requestRegister("DELETE", `/users/${encodeURIComponent(id)}`, {password});
export const loginUser = async credentials => JSON.parse(await requestLogin("POST", "/login", credentials));
export const createMatch = async (playerId, color) => JSON.parse(await requestMatch("POST", "/matches", {playerId, color}));
export const retrieveHistory = async playerId => JSON.parse(await requestMatch("GET", `/matches?playerId=${encodeURIComponent(playerId)}`));
export const retrieveMatch = async code => JSON.parse(await requestMatch("GET", matchPathOf(code)));
export const joinMatch = async (code, playerId) => JSON.parse(await requestMatch("POST", `${matchPathOf(code)}/players`, {playerId}));
export const cancelMatch = (code, playerId) => requestMatch("DELETE", matchPathOf(code), {playerId});
export const moveInMatch = (code, playerId, move) => requestMatch("PUT", `${matchPathOf(code)}/moves/${move}`, {playerId});
export const resignMatch = (code, playerId) => requestMatch("POST", `${matchPathOf(code)}/resignation`, {playerId});
