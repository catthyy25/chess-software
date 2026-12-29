const DEFAULT = "pawn";

export const AVATARS = ["pawn", "knight", "bishop", "rook", "queen", "king"];
export const knownAvatar = avatar => AVATARS.includes(avatar) ? avatar : DEFAULT;
