import {colorOf, outcomeOf} from "../model/match.js";
import {playerIdOf} from "../model/user.js";

const entryOf = async (match, player, findPlayer) => {
    const color = colorOf(match, player);
    return {
        code: match.code,
        color,
        rival: await findPlayer(color === "White" ? match.black : match.white),
        outcome: outcomeOf(match.result, color),
        reason: match.result.reason,
        endedAt: match.endedAt
    };
};

export const retrieveHistoryOperation = (matches, session, findPlayer) => async () => {
    const player = playerIdOf(session.current());
    const finished = player ? await matches.history(player) : [];
    return Promise.all(finished.map(match => entryOf(match, player, findPlayer)));
};
