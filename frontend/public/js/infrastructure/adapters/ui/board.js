import {SQUARES} from "../../../architecture/model/fen.js";

const FIGURES = {k: "♚", q: "♛", r: "♜", b: "♝", n: "♞", p: "♟"};
const TEXT_STYLE = "\uFE0E";

const isDark = index => (Math.floor(index / 8) + index) % 2 === 1;
const isWhite = symbol => symbol === symbol.toUpperCase();
const figureOf = symbol => symbol === " " ? "" : FIGURES[symbol.toLowerCase()] + TEXT_STYLE;

const squareOf = (name, index, onClick) => {
    const square = document.createElement("button");
    square.className = isDark(index) ? "square dark" : "square";
    square.dataset.label = name;
    square.disabled = true;
    square.addEventListener("click", () => onClick(name));
    return square;
};

const drawPiece = (square, symbol) => {
    square.textContent = figureOf(symbol);
    square.classList.toggle("white", isWhite(symbol));
    square.classList.toggle("black", !isWhite(symbol));
    square.ariaLabel = `${square.dataset.label} ${symbol}`.trim();
};

const mark = (square, name, targets) => {
    square.classList.toggle("selected", square.dataset.label === name);
    square.classList.toggle("target", targets.includes(square.dataset.label));
};

const light = (container, index) => {
    container.style.setProperty("--column", index % 8);
    container.style.setProperty("--row", Math.floor(index / 8));
};

export const createBoard = (container, onClick) => {
    const squares = SQUARES.map((name, index) => squareOf(name, index, onClick));
    let flipped = false;
    container.append(...squares);
    return {
        flip: () => {
            flipped = true;
            container.append(...squares.toReversed());
        },
        draw: symbols => squares.forEach((square, index) => drawPiece(square, symbols[index])),
        select: (name, targets) => squares.forEach(square => mark(square, name, targets)),
        enable: enabled => squares.forEach(square => square.disabled = !enabled),
        spotlight: (visible, index) => {
            container.classList.toggle("spotlight", visible);
            if (visible) light(container, flipped ? 63 - index : index);
        }
    };
};
