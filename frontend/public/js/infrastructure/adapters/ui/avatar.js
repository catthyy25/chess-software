import {AVATARS} from "../../../architecture/model/avatars.js";

const FIGURES = ["♟", "♞", "♝", "♜", "♛", "♚"];
const TEXT_STYLE = "\uFE0E";

export const drawAvatar = (element, avatar) => {
    element.dataset.avatar = avatar;
    element.textContent = FIGURES[AVATARS.indexOf(avatar)] + TEXT_STYLE;
};
