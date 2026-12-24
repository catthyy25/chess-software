const MESSAGES = {
    playing: side => `${side} to move`,
    check: side => `${side} to move, in check`,
    checkmate: side => `Checkmate. ${side === "White" ? "Black" : "White"} wins`,
    stalemate: () => "Draw by stalemate"
};

export const messageOf = (status, side) => MESSAGES[status](side);
export const isFinished = status => ["checkmate", "stalemate"].includes(status);
