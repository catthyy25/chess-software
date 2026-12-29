const answerOf = dialog => new Promise(resolve => {
    dialog.returnValue = "";
    dialog.addEventListener("close", () => resolve(dialog.returnValue), {once: true});
    dialog.showModal();
});

export const askPromotion = async dialog => await answerOf(dialog) || null;

export const askResign = async (dialog, side) => {
    dialog.querySelector("p").textContent = `${side} will lose the game.`;
    return await answerOf(dialog) === "resign";
};
