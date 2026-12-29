import {colorOf, digitsOf, isMatchCode} from "../model/match.js";
import {playerIdOf} from "../model/user.js";

const keeping = (keys, player) => match => {
    keys.remember(match.code, player, match.key);
    return match;
};

export const createRoomOperation = (matches, session, keys) => ({color}) => {
    const player = playerIdOf(session.current());
    return matches.create(player, color).then(keeping(keys, player));
};

export const joinRoomOperation = (matches, session, keys) => ({code}) => {
    const player = playerIdOf(session.current());
    return matches.join(digitsOf(code), player).then(keeping(keys, player));
};

export const cancelRoomOperation = (matches, session, keys) => code => {
    const player = playerIdOf(session.current());
    return matches.cancel(code, player, keys.keyOf(code, player));
};

export const checkRoomOperation = (matches, session) => async code => {
    const match = await matches.retrieve(code);
    return {color: colorOf(match, playerIdOf(session.current())), isReady: Boolean(match.gameId)};
};

export const findRivalOperation = (matches, findPlayer) => async text => {
    const code = digitsOf(text);
    const match = isMatchCode(code) ? await matches.retrieve(code).catch(() => null) : null;
    if (!match || match.gameId) return null;
    return {...await findPlayer(match.white ?? match.black), yourColor: match.white ? "Black" : "White"};
};

export const watchGameOperation = matches => async ({code}) => {
    const match = await matches.retrieve(digitsOf(code));
    if (!match.gameId) throw new Error("This game has not started yet");
    return match;
};
