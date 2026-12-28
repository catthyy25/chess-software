import {joinMatch, retrieveMatch} from "./api.js";
import {drawAvatar, playerWith} from "./avatar.js";
import {connectForm} from "./entrance.js";
import {currentPlayerId} from "./session.js";
import {rememberTheme} from "./theme.js";

const element = id => document.getElementById(id);
const input = document.querySelector("[name=code]");
const codeIn = text => text.replace(/\D/g, "");

const showRival = async match => {
    const {name, avatar} = await playerWith(match.white ?? match.black);
    element("rival-name").textContent = name;
    element("color").textContent = match.white ? "Black" : "White";
    drawAvatar(element("rival").querySelector(".avatar"), avatar);
    element("rival").hidden = false;
};

const search = async () => {
    const code = codeIn(input.value);
    document.querySelector("[role=alert]").textContent = "";
    element("rival").hidden = true;
    const match = code.length === 6 ? await retrieveMatch(code).catch(() => null) : null;
    if (match && !match.gameId && code === codeIn(input.value)) await showRival(match);
};

const join = ({code, theme}) => {
    rememberTheme(theme);
    return joinMatch(codeIn(code), currentPlayerId());
};

input.addEventListener("input", search);
connectForm(join, ({code}) => location.assign(`/game.html#${code}`));
