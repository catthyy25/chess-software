import {enter} from "./session.js";

export const enterWith = async (send, button, error, done = enter) => {
    error.textContent = "";
    button.disabled = true;
    await send().then(done).catch(({message}) => error.textContent = message);
    button.disabled = false;
};

export const connectForm = (send, done, form = document.querySelector("form")) => {
    form.addEventListener("submit", event => {
        event.preventDefault();
        const fields = Object.fromEntries(new FormData(form));
        enterWith(() => send(fields), form.querySelector("button:not([type=button])"), form.querySelector("[role=alert]"), done);
    });
};
