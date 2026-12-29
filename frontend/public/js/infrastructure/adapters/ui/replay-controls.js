import {replayOf} from "../../../architecture/model/replay.js";

const isUseless = (step, {index, total}) => ["first", "previous"].includes(step) ? index === 0 : index === total;

export const createReplayControls = (container, draw) => {
    const buttons = [...container.querySelectorAll("button")];
    let replay = null;
    const show = next => {
        replay = next;
        container.querySelector("span").textContent = `Move ${replay.index} of ${replay.total}`;
        buttons.forEach(button => button.disabled = isUseless(button.dataset.step, replay));
    };
    buttons.forEach(button => button.addEventListener("click", () => {
        show(replay[button.dataset.step]());
        draw(replay);
    }));
    return {
        open: positions => {
            container.hidden = false;
            show(replayOf(positions));
        },
        close: () => container.hidden = true
    };
};
