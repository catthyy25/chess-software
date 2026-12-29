import {AVATARS} from "../architecture/model/avatars.js";
import {updateProfileOperation} from "../architecture/operations/account.js";
import {drawAvatar} from "../infrastructure/adapters/ui/avatar.js";
import {connectForm} from "../infrastructure/adapters/ui/form.js";
import {goHome} from "../infrastructure/adapters/ui/navigation.js";
import {findPlayer, session, users} from "../services.js";

const form = document.querySelector("form");
const saved = document.getElementById("saved");
const updateProfile = updateProfileOperation(users, session);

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
    return updateProfile(fields);
};

const showSaved = () => {
    form.elements.password.value = "";
    saved.textContent = "Your profile has been saved";
};

const show = async user => {
    ["name", "username", "email"].forEach(field => form.elements[field].value = user[field]);
    if (location.hash) document.getElementById("back").href = `/game.html${location.hash}`;
    document.getElementById("avatars").append(...AVATARS.map(optionOf));
    form.elements.avatar.value = (await findPlayer(user.playerId)).avatar;
    connectForm(save, showSaved);
};

if (session.current()?.username) show(session.current());
else {
    session.forget();
    goHome();
}
