import {SQUARES} from "./fen.js";

const isOwn = (symbol, side) => /[a-z]/i.test(symbol) && (symbol === symbol.toUpperCase()) === (side === "White");
const isKing = symbol => symbol.toLowerCase() === "k";

const changedSquare = (from, to, side) => {
    const changed = SQUARES.map((name, index) => ({name, symbol: from[index]}))
        .filter(({symbol}, index) => symbol !== to[index] && isOwn(symbol, side));
    return changed.find(({symbol}) => isKing(symbol)) ?? changed[0];
};

const moveBetween = (before, after) => {
    const origin = changedSquare(before.symbols, after.symbols, before.side);
    const target = changedSquare(after.symbols, before.symbols, before.side);
    const promotion = origin.symbol === target.symbol ? "" : target.symbol.toLowerCase();
    return origin.name + target.name + promotion;
};

export const movesOf = positions => positions.slice(1).map((position, index) => moveBetween(positions[index], position));
