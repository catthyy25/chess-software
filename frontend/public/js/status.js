const rivalOf = side => side === "White" ? "Black" : "White";

const MESSAGES = {
    playing: side => `${side} to move`,
    check: side => `${side} to move, in check`,
    checkmate: side => `Checkmate. ${rivalOf(side)} wins`,
    stalemate: () => "Draw by stalemate"
};

export const messageOf = (status, side) => MESSAGES[status](side);
export const resultOf = (status, side) => status === "checkmate" ? `${rivalOf(side)} wins!` : "Draw";
export const isInCheck = status => ["check", "checkmate"].includes(status);
export const isFinished = status => ["checkmate", "stalemate"].includes(status);
