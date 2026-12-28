import {moveInMatch, resignGame, resignMatch, retrieveMatch, sendMove} from "./api.js";
import {currentPlayerId} from "./session.js";
import {messageOf} from "./status.js";

const colorIn = ({white, black}, player) => {
    if (white === player) return "White";
    return black === player ? "Black" : null;
};

const turnTextFor = color => (status, side) => {
    if (color === null) return messageOf(status, side);
    const turn = side === color ? "Your turn" : "Waiting for your friend";
    return status === "check" ? `${turn}, ${side} in check` : turn;
};

export const isMatchCode = text => /^\d{6}$/.test(text);

export const localTable = id => ({
    id,
    canMove: () => true,
    canResign: true,
    loserIfResigns: side => side,
    turnText: messageOf,
    move: move => sendMove(id, move),
    resign: () => resignGame(id)
});

export const friendTable = async code => {
    const match = await retrieveMatch(code);
    const color = colorIn(match, currentPlayerId());
    return {
        id: match.gameId,
        match,
        color,
        canMove: side => side === color,
        canResign: color !== null,
        loserIfResigns: () => color,
        turnText: turnTextFor(color),
        move: move => moveInMatch(code, currentPlayerId(), move),
        resign: () => resignMatch(code, currentPlayerId())
    };
};
