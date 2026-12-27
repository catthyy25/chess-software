const rivalOf = side => side === "White" ? "Black" : "White";

const MESSAGES = {
    playing: side => `${side} to move`,
    check: side => `${side} to move, in check`,
    checkmate: side => `Checkmate. ${rivalOf(side)} wins`,
    resignation: side => `${side} resigned. ${rivalOf(side)} wins`,
    stalemate: () => "Draw by stalemate",
    "insufficient material": () => "Draw by insufficient material"
};

const WINS = ["checkmate", "resignation"];
const DRAWS = ["stalemate", "insufficient material"];

export const messageOf = (status, side) => MESSAGES[status](side);
export const resultOf = (status, side) => WINS.includes(status) ? `${rivalOf(side)} wins!` : "Draw";
export const isInCheck = status => ["check", "checkmate"].includes(status);
export const isFinished = status => [...WINS, ...DRAWS].includes(status);
