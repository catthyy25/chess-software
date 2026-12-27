export const askResign = (dialog, side) => new Promise(resolve => {
    dialog.querySelector("p").textContent = `${side} will lose the game.`;
    dialog.returnValue = "";
    dialog.addEventListener("close", () => resolve(dialog.returnValue === "resign"), {once: true});
    dialog.showModal();
});
