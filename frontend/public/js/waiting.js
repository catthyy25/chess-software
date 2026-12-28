import {cancelMatch, retrieveMatch} from "./api.js";
import {enterWith} from "./entrance.js";
import {currentPlayerId} from "./session.js";

const element = id => document.getElementById(id);
const code = location.hash.slice(1);
const cancel = element("cancel");

const show = match => {
    element("color").textContent = match.white === currentPlayerId() ? "White" : "Black";
    if (match.gameId) location.replace(`/game.html#${code}`);
};

const wait = async () => {
    await retrieveMatch(code).then(show).catch(({message}) => element("error").textContent = message);
    setTimeout(wait, 1000);
};

element("code").textContent = `${code.slice(0, 3)} ${code.slice(3)}`;
element("copy").addEventListener("click", async () => {
    await navigator.clipboard.writeText(code);
    element("copy").textContent = "Copied";
});
cancel.addEventListener("click", () => enterWith(() => cancelMatch(code, currentPlayerId()),
    cancel, element("error"), () => location.replace("/play.html")));
wait();
