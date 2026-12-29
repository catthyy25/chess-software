import {cancelRoomOperation, checkRoomOperation} from "../architecture/operations/rooms.js";
import {submitWith} from "../infrastructure/adapters/ui/form.js";
import {codeInAddress} from "../infrastructure/adapters/ui/navigation.js";
import {keys, matches, session} from "../services.js";

const element = id => document.getElementById(id);
const code = codeInAddress();
const cancel = element("cancel");
const checkRoom = checkRoomOperation(matches, session);
const cancelRoom = cancelRoomOperation(matches, session, keys);

const show = ({color, isReady}) => {
    element("color").textContent = color;
    if (isReady) location.replace(`/game.html#${code}`);
};

const wait = async () => {
    await checkRoom(code).then(show).catch(({message}) => element("error").textContent = message);
    setTimeout(wait, 1000);
};

element("code").textContent = `${code.slice(0, 3)} ${code.slice(3)}`;
element("copy").addEventListener("click", async () => {
    await navigator.clipboard.writeText(code);
    element("copy").textContent = "Copied";
});
cancel.addEventListener("click", () => submitWith(() => cancelRoom(code), cancel, element("error"),
    () => location.replace("/play.html")));
wait();
