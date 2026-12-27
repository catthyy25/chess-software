const KEY = "user";

export const currentUser = () => JSON.parse(sessionStorage.getItem(KEY));

export const remember = user => sessionStorage.setItem(KEY, JSON.stringify(user));

export const enter = user => {
    remember(user);
    location.assign("/game.html");
};

export const leave = () => {
    sessionStorage.removeItem(KEY);
    location.assign("/");
};
