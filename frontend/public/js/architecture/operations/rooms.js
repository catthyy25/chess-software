import {colorOf, digitsOf, isMatchCode} from "../model/match.js";
import {playerIdOf} from "../model/user.js";

export const createRoomOperation = (matches, session) => ({color}) =>
    matches.create(playerIdOf(session.current()), color);

export const joinRoomOperation = (matches, session) => ({code}) =>
    matches.join(digitsOf(code), playerIdOf(session.current()));

export const cancelRoomOperation = (matches, session) => code =>
    matches.cancel(code, playerIdOf(session.current()));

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
