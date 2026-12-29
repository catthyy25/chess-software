export const playerIdOf = user => user?.playerId ?? user?.id;
export const isSpectator = user => user?.type === "Spectator";
