import {createGame, retrieveGame, retrieveStatus, sendMove} from "./api.js";
import {createBoard} from "./board.js";
import {positionsOf} from "./fen.js";
import {drawMoves} from "./moves.js";
import {askPromotion, isPromotion} from "./promotion.js";
import {isFinished, messageOf} from "./status.js";

const element = id => document.getElementById(id);
const gameId = () => location.hash.slice(1);
let origin = null;
let symbols = [];

const select = name => {
    origin = name;
    board.select(name);
};

const show = async game => {
    const positions = positionsOf(game);
    const {side} = positions.at(-1);
    symbols = positions.at(-1).symbols;
    board.draw(symbols);
    drawMoves(element("moves"), positions);
    const status = await retrieveStatus(gameId());
    element("status").textContent = messageOf(status, side);
    board.enable(!isFinished(status));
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

const start = async () => {
    const id = await createGame();
    history.replaceState(null, "", `#${id}`);
    select(null);
    await show(await retrieveGame(id));
};

const board = createBoard(element("board"), click);
element("new-game").addEventListener("click", () => attempt(start));
if (gameId()) attempt(async () => show(await retrieveGame(gameId())));
