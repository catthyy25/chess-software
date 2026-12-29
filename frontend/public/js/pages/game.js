import {isMatchCode} from "../architecture/model/match.js";
import {isPromotion} from "../architecture/model/promotion.js";
import {isSpectator} from "../architecture/model/user.js";
import {openLocalTableOperation, openMatchTableOperation, startGameOperation} from "../architecture/operations/open-table.js";
import {readGameOperation} from "../architecture/operations/read-game.js";
import {applyTheme} from "../infrastructure/adapters/storage/theme.js";
import {askPromotion, askResign} from "../infrastructure/adapters/ui/dialogs.js";
import {createGameView} from "../infrastructure/adapters/ui/game-view.js";
import {codeInAddress, goToMenu} from "../infrastructure/adapters/ui/navigation.js";
import {findPlayer, games, keys, localGames, matches, session} from "../services.js";

const element = id => document.getElementById(id);
const readGame = readGameOperation(isMatchCode(codeInAddress()) ? games : localGames);
const startGame = startGameOperation(localGames);
const openLocalTable = openLocalTableOperation(localGames);
const openMatchTable = openMatchTableOperation(games, matches, session, keys);
let table = null;
let shown = "";
let game = null;

const update = async text => {
    if (text.length <= shown.length) return;
    shown = text;
    game = await readGame(table.id, text);
    view.show(game, table);
};

const attempt = async action => {
    element("error").textContent = "";
    await action().catch(({message}) => element("error").textContent = message);
};

const move = async (origin, target) => {
    const promotion = isPromotion(game.symbols, origin, target) ? await askPromotion(element("promotion")) : "";
    if (promotion !== null) await update(await table.move(origin + target + promotion));
};

const resign = async () => {
    if (!await askResign(element("resign-dialog"), table.loserIfResigns(game.side))) return;
    await update(await table.resign());
};

const open = async next => {
    table = next;
    shown = "";
    await update(await table.load());
};

const start = async () => {
    if (table?.match) return goToMenu();
    const next = await startGame();
    history.replaceState(null, "", `#${next.id}`);
    await open(next);
};

const follow = async () => {
    const isOnline = await table.load().then(update).then(() => true, () => false);
    element("connection").textContent = isOnline ? "" : "Connection lost. Trying again...";
    if (!game?.isFinished) setTimeout(follow, 1000);
};

const watchFriend = async () => {
    const isConnected = game.isFinished || await table.isFriendConnected().catch(() => true);
    element("friend").textContent = isConnected ? "" : "Your friend is disconnected";
    if (!game.isFinished) setTimeout(watchFriend, 5000);
};

const openMatch = async code => {
    const next = await openMatchTable(code);
    if (!next.id) return location.replace(`/waiting.html#${code}`);
    view.prepareMatch(code, next.color, await findPlayer(next.match.white), await findPlayer(next.match.black));
    await open(next);
    watchFriend();
    await follow();
};

const view = createGameView(element, (origin, target) => attempt(() => move(origin, target)));
applyTheme(element("board"));
element("new-game").addEventListener("click", () => attempt(start));
element("resign").addEventListener("click", () => attempt(resign));
element("play-again").addEventListener("click", () => attempt(start));
if (isMatchCode(codeInAddress())) attempt(() => openMatch(codeInAddress()));
else if (isSpectator(session.current())) location.replace("/watch.html");
else if (codeInAddress()) attempt(() => open(openLocalTable(codeInAddress())));
