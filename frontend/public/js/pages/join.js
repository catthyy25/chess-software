import {findRivalOperation, joinRoomOperation} from "../architecture/operations/rooms.js";
import {rememberTheme} from "../infrastructure/adapters/storage/theme.js";
import {drawAvatar} from "../infrastructure/adapters/ui/avatar.js";
import {connectForm} from "../infrastructure/adapters/ui/form.js";
import {goToGame} from "../infrastructure/adapters/ui/navigation.js";
import {findPlayer, keys, matches, session} from "../services.js";

const element = id => document.getElementById(id);
const input = document.querySelector("[name=code]");
const joinRoom = joinRoomOperation(matches, session, keys);
const findRival = findRivalOperation(matches, findPlayer);

const showRival = ({name, avatar, yourColor}) => {
    element("rival-name").textContent = name;
    element("color").textContent = yourColor;
    drawAvatar(element("rival").querySelector(".avatar"), avatar);
    element("rival").hidden = false;
};

const search = async () => {
    const text = input.value;
    document.querySelector("[role=alert]").textContent = "";
    element("rival").hidden = true;
    const rival = await findRival(text);
    if (rival && text === input.value) showRival(rival);
};

input.addEventListener("input", search);
connectForm(fields => {
    rememberTheme(fields.theme);
    return joinRoom(fields);
}, goToGame);
