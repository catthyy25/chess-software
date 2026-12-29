import {isWin, rivalOf} from "../../../architecture/model/status.js";

const MESSAGES = {
    playing: side => `${side} to move`,
    check: side => `${side} to move, in check`,
    checkmate: side => `Checkmate. ${rivalOf(side)} wins`,
    resignation: side => `${side} resigned. ${rivalOf(side)} wins`,
    stalemate: () => "Draw by stalemate",
    "insufficient material": () => "Draw by insufficient material"
};

const friendTurnOf = (status, side, color) => {
    const turn = side === color ? "Your turn" : "Waiting for your friend";
    return status === "check" ? `${turn}, ${side} in check` : turn;
};

export const endOf = ({status, loser}) => MESSAGES[status](loser);
export const winnerOf = ({status, loser}) => isWin(status) ? `${rivalOf(loser)} wins!` : "Draw";
export const turnOf = ({status, side}, color) => color ? friendTurnOf(status, side, color) : MESSAGES[status](side);
