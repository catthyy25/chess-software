import {enter} from "./session.js";

export const enterWith = async (send, button, error) => {
    error.textContent = "";
    button.disabled = true;
    await send().then(enter).catch(({message}) => error.textContent = message);
    button.disabled = false;
};

export const connectForm = send => {
    const form = document.querySelector("form");
    form.addEventListener("submit", event => {
        event.preventDefault();
        const fields = Object.fromEntries(new FormData(form));
        enterWith(() => send(fields), form.querySelector("button"), form.querySelector("[role=alert]"));
    });
};
