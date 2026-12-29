import {retrieveHistoryOperation} from "../architecture/operations/retrieve-history.js";
import {historyRowOf} from "../infrastructure/adapters/ui/history-row.js";
import {findPlayer, matches, session} from "../services.js";

const message = document.getElementById("history-message");
const retrieveHistory = retrieveHistoryOperation(matches, session, findPlayer);

const show = games => {
    message.textContent = games.length ? "Click a game to see its board." : "The games you finish with a friend will appear here.";
    document.getElementById("history").append(...games.map(historyRowOf));
};

retrieveHistory().then(show).catch(error => message.textContent = error.message);
