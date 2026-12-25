const KEY = "player";

export const currentPlayer = () => sessionStorage.getItem(KEY);

export const enter = ({username, name}) => {
    sessionStorage.setItem(KEY, username ?? name);
    location.assign("/game.html");
};

export const leave = () => {
    sessionStorage.removeItem(KEY);
    location.assign("/");
};
