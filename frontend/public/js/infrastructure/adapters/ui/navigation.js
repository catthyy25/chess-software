export const goHome = () => location.assign("/");
export const goToMenu = () => location.assign("/play.html");
export const goToGame = ({code}) => location.assign(`/game.html#${code}`);
export const goToWaiting = ({code}) => location.assign(`/waiting.html#${code}`);
export const codeInAddress = () => location.hash.slice(1);
