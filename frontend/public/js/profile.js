import {updateUser} from "./api.js";
import {AVATARS, avatarOf, drawAvatar} from "./avatar.js";
import {connectForm} from "./entrance.js";
import {currentUser, leave, remember} from "./session.js";

const form = document.querySelector("form");
const saved = document.getElementById("saved");

const optionOf = avatar => {
    const label = document.createElement("label");
    const input = Object.assign(document.createElement("input"), {type: "radio", name: "avatar", value: avatar, ariaLabel: avatar});
    const picture = Object.assign(document.createElement("span"), {className: "avatar"});
    drawAvatar(picture, avatar);
    label.append(input, picture);
    return label;
};

const save = fields => {
    saved.textContent = "";
    return updateUser(currentUser().id, fields);
};

const showSaved = user => {
    remember(user);
    form.elements.password.value = "";
    saved.textContent = "Your profile has been saved";
};

const show = async user => {
    ["name", "username", "email"].forEach(field => form.elements[field].value = user[field]);
    if (location.hash) document.getElementById("back").href = `/game.html${location.hash}`;
    document.getElementById("avatars").append(...AVATARS.map(optionOf));
    form.elements.avatar.value = await avatarOf(user);
    connectForm(save, showSaved);
};

if (currentUser()?.username) show(currentUser());
else leave();
