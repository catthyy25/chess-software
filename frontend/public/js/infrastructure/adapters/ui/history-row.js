import {drawAvatar} from "./avatar.js";

const create = (tag, properties) => Object.assign(document.createElement(tag), properties);
const dateOf = text => new Date(text).toLocaleDateString("en", {dateStyle: "medium"});

export const historyRowOf = ({code, color, rival, outcome, reason, endedAt}) => {
    const picture = create("span", {className: "avatar", ariaHidden: "true"});
    const text = create("span", {className: "game"});
    const link = create("a", {href: `/game.html#${code}`});
    const row = create("li");
    drawAvatar(picture, rival.avatar);
    text.append(create("b", {textContent: rival.name}),
        create("small", {textContent: `You played ${color}`}),
        create("small", {textContent: `By ${reason}, ${dateOf(endedAt)}`}));
    link.append(picture, text, create("b", {className: `outcome ${outcome.toLowerCase()}`, textContent: outcome}));
    row.append(link);
    return row;
};
