import {endOf, turnOf, winnerOf} from "./messages.js";
import {drawMoves} from "./move-list.js";
import {createMovePicker} from "./move-picker.js";
import {createReplayControls} from "./replay-controls.js";
import {drawSeats, markTurn} from "./seats.js";

export const createGameView = (element, play) => {
    const picker = createMovePicker(element("board"), play);
    let shown = null;
    const controls = createReplayControls(element("replay"), replay => picker.replay(replay, shown));
    const showEnd = game => {
        const dialog = element("result");
        dialog.querySelector("h2").textContent = winnerOf(game);
        dialog.querySelector("p").textContent = `by ${game.status}`;
        dialog.showModal();
    };
    return {
        prepareMatch: (code, color, white, black) => {
            element("new-game").hidden = true;
            element("play-again").hidden = color === null;
            element("code").textContent = `Code to watch: ${code.slice(0, 3)} ${code.slice(3)}`;
            if (color === "Black") picker.flip();
            drawSeats(element("seats"), white, black, color);
        },
        show: (game, table) => {
            shown = game;
            picker.show(game, !game.isFinished && table.canMove(game.side));
            drawMoves(element("moves"), game.moves);
            markTurn(element("seats"), game.isFinished ? null : game.side);
            element("resign").hidden = game.isFinished || !table.canResign;
            element("status").textContent = game.isFinished ? endOf(game) : turnOf(game, table.color);
            if (!game.isFinished) return controls.close();
            controls.open(game.positions);
            showEnd(game);
        }
    };
};
