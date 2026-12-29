import {createGame, retrieveGame, retrieveMoves, retrieveStatus} from "./api.js";
import {createBoard} from "./board.js";
import {kingOf, loserOf, positionsOf} from "./fen.js";
import {drawMoves} from "./moves.js";
import {askPromotion, isPromotion} from "./promotion.js";
import {askResign} from "./resign.js";
import {showResult} from "./result.js";
import {drawSeats, markTurn} from "./seats.js";
import {isSpectator} from "./session.js";
import {isFinished, isInCheck, messageOf} from "./status.js";
import {friendTable, isMatchCode, localTable} from "./tables.js";
import {applyTheme} from "./theme.js";

const element = id => document.getElementById(id);
const hash = () => location.hash.slice(1);
let table = null;
let shown = "";
let finished = false;
let origin = null;
let symbols = [];
let side = "White";
let moves = [];

const targetsOf = name => moves.filter(move => move.startsWith(name)).map(move => move.slice(2));

const select = name => {
    origin = name;
    board.select(name, targetsOf(name));
};

const showEnd = (status, loser) => {
    element("status").textContent = messageOf(status, loser);
    showResult(element("result"), status, loser);
};

const show = async game => {
    shown = game;
    const positions = positionsOf(game);
    ({symbols, side} = positions.at(-1));
    select(null);
    board.draw(symbols);
    drawMoves(element("moves"), positions);
    const status = await retrieveStatus(table.id);
    moves = await retrieveMoves(table.id);
    finished = isFinished(status);
    board.enable(!finished && table.canMove(side));
    board.spotlight(isInCheck(status), kingOf(symbols, side));
    markTurn(element("seats"), finished ? null : side);
    element("resign").hidden = finished || !table.canResign;
    if (finished) showEnd(status, loserOf(game));
    else element("status").textContent = table.turnText(status, side);
};

const update = async game => {
    if (game.length > shown.length) await show(game);
};

const attempt = async action => {
    element("error").textContent = "";
    await action().catch(error => element("error").textContent = error.message);
};

const move = async target => {
    const from = origin;
    select(null);
    const promotion = isPromotion(symbols, from, target) ? await askPromotion(element("promotion")) : "";
    if (promotion === null) return;
    await update(await table.move(from + target + promotion));
};

const click = name => {
    if (origin === null) return select(name);
    if (origin === name) return select(null);
    return attempt(() => move(name));
};

const resign = async () => {
    if (!await askResign(element("resign-dialog"), table.loserIfResigns(side))) return;
    await update(await table.resign());
};

const open = async next => {
    table = next;
    shown = "";
    await update(await retrieveGame(table.id));
};

const start = async () => {
    if (table?.match) return location.assign("/play.html");
    const id = await createGame();
    history.replaceState(null, "", `#${id}`);
    await open(localTable(id));
};

const follow = async () => {
    await retrieveGame(table.id).then(update).catch(() => {});
    if (!finished) setTimeout(follow, 1000);
};

const openMatch = async code => {
    const next = await friendTable(code);
    if (!next.id) return location.replace(`/waiting.html#${code}`);
    element("new-game").hidden = true;
    element("code").textContent = `Code to watch: ${code.slice(0, 3)} ${code.slice(3)}`;
    element("play-again").hidden = next.color === null;
    if (next.color === "Black") board.flip();
    await drawSeats(element("seats"), next.match, next.color);
    await open(next);
    await follow();
};

const board = createBoard(element("board"), click);
applyTheme(element("board"));
element("new-game").addEventListener("click", () => attempt(start));
element("resign").addEventListener("click", () => attempt(resign));
element("play-again").addEventListener("click", () => attempt(start));
if (isMatchCode(hash())) attempt(() => openMatch(hash()));
else if (isSpectator()) location.replace("/watch.html");
else if (hash()) attempt(() => open(localTable(hash())));
