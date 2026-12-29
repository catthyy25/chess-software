export const START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
export const AFTER_E4 = `${START}\nrnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1`;

export const inMemorySession = (user = null) => ({
    current: () => user,
    remember: next => { user = next; },
    forget: () => { user = null; }
});

export const inMemoryKeys = (saved = {}) => ({
    keyOf: (code, player) => saved[code + player],
    remember: (code, player, key) => { saved[code + player] = key; }
});

export const inMemoryPlayers = (...players) => ({
    createGuest: async () => ({id: "guest-1", name: "Invitado-1"}),
    retrieve: async id => players.find(player => player.id === id) ?? Promise.reject(new Error("Player not found"))
});

export const inMemoryMatches = (...matches) => ({
    create: async (player, color) => ({code: "123456", key: "key-1", [color.toLowerCase()]: player}),
    retrieve: async code => matches.find(match => match.code === code) ?? Promise.reject(new Error("Match not found")),
    join: async (code, player) => ({code, player, key: "key-2"}),
    cancel: async (code, player, key) => `${code} ${player} ${key}`,
    move: async (code, player, key, move) => `${code} ${player} ${key} ${move}`,
    resign: async (code, player, key) => `${code} ${player} ${key}`,
    presence: async (code, player, key) => key ? "connected" : "disconnected",
    history: async player => matches.filter(match => match.result && [match.white, match.black].includes(player))
});

export const inMemoryGames = (text = START, status = "playing") => ({
    create: async () => "game-1",
    retrieve: async () => text,
    status: async () => status,
    legalMoves: async () => ["e2e4"],
    move: async (id, move) => `${id} ${move}`,
    resign: async id => id
});
