export const isMatchCode = text => /^\d{6}$/.test(text);
export const digitsOf = text => text.replace(/\D/g, "");

export const colorOf = ({white, black}, player) => {
    if (white === player) return "White";
    return black === player ? "Black" : null;
};

export const outcomeOf = ({winner}, color) => {
    if (!winner) return "Draw";
    return winner === color ? "Won" : "Lost";
};
