const KEY = "user";

export const browserSessionStore = {
    current: () => JSON.parse(sessionStorage.getItem(KEY)),
    remember: user => sessionStorage.setItem(KEY, JSON.stringify(user)),
    forget: () => sessionStorage.removeItem(KEY)
};
