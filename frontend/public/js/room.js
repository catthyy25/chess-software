import {createMatch} from "./api.js";
import {connectForm} from "./entrance.js";
import {currentPlayerId} from "./session.js";
import {rememberTheme} from "./theme.js";

const create = ({color, theme}) => {
    rememberTheme(theme);
    return createMatch(currentPlayerId(), color);
};

connectForm(create, ({code}) => location.assign(`/waiting.html#${code}`));
