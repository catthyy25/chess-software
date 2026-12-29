import {retrieveMatch} from "./api.js";
import {connectForm} from "./entrance.js";

const started = match => {
    if (!match.gameId) throw new Error("This game has not started yet");
    return match;
};

const find = async ({code}) => started(await retrieveMatch(code.replace(" ", "")));

connectForm(find, ({code}) => location.assign(`/game.html#${code}`));
