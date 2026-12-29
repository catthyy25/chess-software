const nameOf = (code, player) => `key-${code}-${player}`;

export const browserKeyStore = {
    keyOf: (code, player) => localStorage.getItem(nameOf(code, player)),
    remember: (code, player, key) => localStorage.setItem(nameOf(code, player), key)
};
