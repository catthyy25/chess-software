const KEY = "theme";

export const rememberTheme = theme => sessionStorage.setItem(KEY, theme);
export const applyTheme = board => board.dataset.theme = sessionStorage.getItem(KEY) ?? "violet";
