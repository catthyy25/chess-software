import {colorOf} from "../model/match.js";
import {playerIdOf} from "../model/user.js";

export const openLocalTableOperation = games => id => ({
    id,
    canMove: () => true,
    canResign: true,
    loserIfResigns: side => side,
    load: () => games.retrieve(id),
    move: move => games.move(id, move),
    resign: () => games.resign(id)
});

export const startGameOperation = games => async () => openLocalTableOperation(games)(await games.create());

export const openMatchTableOperation = (games, matches, session, keys) => async code => {
    const player = playerIdOf(session.current());
    const match = await matches.retrieve(code);
    const color = colorOf(match, player);
    const key = keys.keyOf(code, player);
    return {
        id: match.gameId,
        match,
        color,
        canMove: side => side === color,
        canResign: color !== null,
        loserIfResigns: () => color,
        isFriendConnected: async () => color === null || await matches.presence(code, player, key) === "connected",
        load: () => games.retrieve(match.gameId),
        move: move => matches.move(code, player, key, move),
        resign: () => matches.resign(code, player, key)
    };
};
