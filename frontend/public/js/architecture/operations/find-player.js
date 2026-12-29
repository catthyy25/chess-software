import {knownAvatar} from "../model/avatars.js";

export const findPlayerOperation = players => async id => {
    const player = id ? await players.retrieve(id).catch(() => null) : null;
    return {name: player?.name ?? "Player", avatar: knownAvatar(player?.avatar)};
};
