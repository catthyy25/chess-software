const request = async (method, path) => {
    const response = await fetch(path, {method});
    const text = await response.text();
    if (response.status >= 500) throw new Error("The game service is not available");
    if (!response.ok) throw new Error(text);
    return text;
};

const pathOf = id => `/games/${encodeURIComponent(id)}`;

export const createGame = () => request("POST", "/games");
export const retrieveGame = id => request("GET", pathOf(id));
export const retrieveStatus = id => request("GET", `${pathOf(id)}/status`);
export const sendMove = (id, move) => request("PUT", `${pathOf(id)}/${move}`);
