import {retrieveHistory} from "./api.js";
import {drawAvatar, playerWith} from "./avatar.js";
import {currentPlayerId} from "./session.js";

const message = document.getElementById("history-message");
const create = (tag, properties) => Object.assign(document.createElement(tag), properties);
const dateOf = match => new Date(match.endedAt).toLocaleDateString("en", {dateStyle: "medium"});

const outcomeOf = ({winner}, color) => {
    if (!winner) return "Draw";
    return winner === color ? "Won" : "Lost";
};

const rowOf = async (match, player) => {
    const color = match.white === player ? "White" : "Black";
    const rival = await playerWith(color === "White" ? match.black : match.white);
    const outcome = outcomeOf(match.result, color);
    const picture = create("span", {className: "avatar", ariaHidden: "true"});
    const text = create("span", {className: "game"});
    const link = create("a", {href: `/game.html#${match.code}`});
    drawAvatar(picture, rival.avatar);
    text.append(create("b", {textContent: rival.name}),
        create("small", {textContent: `You played ${color}`}),
        create("small", {textContent: `By ${match.result.reason}, ${dateOf(match)}`}));
    link.append(picture, text, create("b", {className: `outcome ${outcome.toLowerCase()}`, textContent: outcome}));
    const row = create("li");
    row.append(link);
    return row;
};

const show = async player => {
    const matches = player ? await retrieveHistory(player) : [];
    message.textContent = matches.length ? "Click a game to see its board." : "The games you finish with a friend will appear here.";
    document.getElementById("history").append(...await Promise.all(matches.map(match => rowOf(match, player))));
};

show(currentPlayerId()).catch(error => message.textContent = error.message);
