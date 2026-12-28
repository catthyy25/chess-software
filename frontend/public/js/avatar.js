import {retrievePlayer} from "./api.js";

const DEFAULT = "pawn";
const SYMBOLS = new Map([["pawn", "♟"], ["knight", "♞"], ["bishop", "♝"], ["rook", "♜"], ["queen", "♛"], ["king", "♚"]]);

export const AVATARS = [...SYMBOLS.keys()];

export const playerWith = async id => {
    const player = id ? await retrievePlayer(id).catch(() => null) : null;
    return {name: player?.name ?? "Player", avatar: AVATARS.includes(player?.avatar) ? player.avatar : DEFAULT};
};

export const avatarOf = async ({playerId}) => (await playerWith(playerId)).avatar;

export const drawAvatar = (element, avatar) => {
    element.dataset.avatar = avatar;
    element.textContent = `${SYMBOLS.get(avatar)}\uFE0E`;
};
