import {drawAvatar} from "./avatar.js";

const seatOf = ({name, avatar}, color) => {
    const seat = Object.assign(document.createElement("div"), {className: "seat"});
    const picture = Object.assign(document.createElement("span"), {className: "avatar", ariaHidden: "true"});
    drawAvatar(picture, avatar);
    seat.dataset.color = color;
    seat.append(picture, name, Object.assign(document.createElement("small"), {textContent: color}));
    return seat;
};

export const drawSeats = (container, white, black, bottom) => {
    const seats = [seatOf(black, "Black"), seatOf(white, "White")];
    container.replaceChildren(...bottom === "Black" ? seats.toReversed() : seats);
};

export const markTurn = (container, side) =>
    [...container.children].forEach(seat => seat.classList.toggle("turn", seat.dataset.color === side));
