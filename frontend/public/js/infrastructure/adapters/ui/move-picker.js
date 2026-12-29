import {createBoard} from "./board.js";

export const createMovePicker = (container, play) => {
    let origin = null;
    let legalMoves = [];
    const targetsOf = name => legalMoves.filter(move => move.startsWith(name)).map(move => move.slice(2));
    const select = name => {
        origin = name;
        board.select(name, targetsOf(name));
    };
    const click = name => {
        if (origin === null) return select(name);
        const from = origin;
        select(null);
        return from === name ? null : play(from, name);
    };
    const board = createBoard(container, click);
    return {
        flip: board.flip,
        show: (game, canMove) => {
            legalMoves = game.legalMoves;
            select(null);
            board.draw(game.symbols);
            board.enable(canMove);
            board.spotlight(game.isInCheck, game.king);
        },
        replay: ({symbols, index, total}, game) => {
            board.draw(symbols);
            board.spotlight(game.isInCheck && index === total, game.king);
        }
    };
};
