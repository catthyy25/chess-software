import {createGame, resignGame, retrieveGame, retrieveMoves, retrieveStatus, sendMove} from "./api.js";
import {createBoard} from "./board.js";
import {kingOf, positionsOf} from "./fen.js";
import {drawMoves} from "./moves.js";
import {askPromotion, isPromotion} from "./promotion.js";
import {askResign} from "./resign.js";
import {showResult} from "./result.js";
import {isFinished, isInCheck, messageOf} from "./status.js";

const element = id => document.getElementById(id);
const gameId = () => location.hash.slice(1);
let origin = null;
let symbols = [];
let side = "White";
let moves = [];

const targetsOf = name => moves.filter(move => move.startsWith(name)).map(move => move.slice(2));

const select = name => {
    origin = name;
    board.select(name, targetsOf(name));
};

const show = async game => {
    const positions = positionsOf(game);
    ({symbols, side} = positions.at(-1));
    board.draw(symbols);
    drawMoves(element("moves"), positions);
    const status = await retrieveStatus(gameId());
    moves = await retrieveMoves(gameId());
    element("status").textContent = messageOf(status, side);
    board.enable(!isFinished(status));
    element("resign").hidden = isFinished(status);
    board.spotlight(isInCheck(status), kingOf(symbols, side));
    if (isFinished(status)) showResult(element("result"), status, side);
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
    await show(await sendMove(gameId(), from + target + promotion));
};

const click = name => {
    if (origin === null) return select(name);
    if (origin === name) return select(null);
    return attempt(() => move(name));
};

const resign = async () => {
    if (!await askResign(element("resign-dialog"), side)) return;
    select(null);
    await show(await resignGame(gameId()));
};

const start = async () => {
    const id = await createGame();
    history.replaceState(null, "", `#${id}`);
    select(null);
    await show(await retrieveGame(id));
};

const board = createBoard(element("board"), click);
element("new-game").addEventListener("click", () => attempt(start));
element("resign").addEventListener("click", () => attempt(resign));
element("play-again").addEventListener("click", () => attempt(start));
if (gameId()) attempt(async () => show(await retrieveGame(gameId())));
