import {drawAvatar} from "../infrastructure/adapters/ui/avatar.js";
import {goHome} from "../infrastructure/adapters/ui/navigation.js";
import {findPlayer, session} from "../services.js";

const profile = document.getElementById("profile");

const leave = () => {
    session.forget();
    goHome();
};

const show = async user => {
    document.getElementById("player-name").textContent = user.username ?? user.name;
    if (user.username) profile.href = "/profile.html";
    drawAvatar(profile.querySelector(".avatar"), (await findPlayer(user.playerId)).avatar);
};

document.getElementById("leave").addEventListener("click", leave);
profile.addEventListener("click", () => profile.hash = location.hash);
if (session.current()) show(session.current());
else leave();
