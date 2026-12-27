export const SQUARES = [8, 7, 6, 5, 4, 3, 2, 1].flatMap(rank => [..."abcdefgh"].map(file => file + rank));

const symbolsIn = board => [...board.replaceAll("/", "").replace(/\d/g, empties => " ".repeat(empties))];

const positionOf = line => {
    const [board, side] = line.split(" ");
    return {symbols: symbolsIn(board), side: side === "w" ? "White" : "Black"};
};

export const kingOf = (symbols, side) => symbols.indexOf(side === "White" ? "K" : "k");
export const positionsOf = game => game.split("\n").filter(line => line.includes("/")).map(positionOf);
