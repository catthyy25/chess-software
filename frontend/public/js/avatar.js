import {retrievePlayer} from "./api.js";

const DEFAULT = "pawn";
const SYMBOLS = new Map([["pawn", "♟"], ["knight", "♞"], ["bishop", "♝"], ["rook", "♜"], ["queen", "♛"], ["king", "♚"]]);

export const AVATARS = [...SYMBOLS.keys()];

export const avatarOf = async ({playerId}) => {
    const player = playerId ? await retrievePlayer(playerId).catch(() => null) : null;
    return AVATARS.includes(player?.avatar) ? player.avatar : DEFAULT;
};

export const drawAvatar = (element, avatar) => {
    element.dataset.avatar = avatar;
    element.textContent = `${SYMBOLS.get(avatar)}\uFE0E`;
};
