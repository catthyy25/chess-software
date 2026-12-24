import {SQUARES} from "./fen.js";

const isPawn = symbol => symbol.toLowerCase() === "p";
const isLastRank = square => /[18]$/.test(square);

export const isPromotion = (symbols, origin, target) =>
    isPawn(symbols[SQUARES.indexOf(origin)]) && isLastRank(target);

export const askPromotion = dialog => new Promise(resolve => {
    dialog.returnValue = "";
    dialog.addEventListener("close", () => resolve(dialog.returnValue || null), {once: true});
    dialog.showModal();
});
