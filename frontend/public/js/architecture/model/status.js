const WINS = ["checkmate", "resignation"];
const DRAWS = ["stalemate", "insufficient material"];

export const rivalOf = side => side === "White" ? "Black" : "White";
export const isWin = status => WINS.includes(status);
export const isInCheck = status => ["check", "checkmate"].includes(status);
export const isFinished = status => [...WINS, ...DRAWS].includes(status);
