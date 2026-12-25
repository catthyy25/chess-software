import {resultOf} from "./status.js";

export const showResult = (dialog, status, side) => {
    dialog.querySelector("h2").textContent = resultOf(status, side);
    dialog.querySelector("p").textContent = `by ${status}`;
    dialog.showModal();
};
