import {avatarOf, drawAvatar} from "./avatar.js";
import {currentUser, leave} from "./session.js";

const profile = document.getElementById("profile");

const show = async user => {
    document.getElementById("player-name").textContent = user.username ?? user.name;
    if (user.username) profile.href = "/profile.html";
    drawAvatar(profile.querySelector(".avatar"), await avatarOf(user));
};

document.getElementById("leave").addEventListener("click", leave);
profile.addEventListener("click", () => profile.hash = location.hash);
if (currentUser()) show(currentUser());
else leave();
