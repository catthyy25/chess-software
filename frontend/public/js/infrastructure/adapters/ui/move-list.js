const rowOf = (move, index, moves) => {
    const row = document.createElement("li");
    row.textContent = [move, moves[index + 1]].filter(Boolean).join("  ");
    return row;
};

export const drawMoves = (list, moves) => {
    list.replaceChildren(...moves.map(rowOf).filter((_, index) => index % 2 === 0));
    list.scrollTop = list.scrollHeight;
};
