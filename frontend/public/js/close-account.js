import {deleteUser} from "./api.js";
import {connectForm} from "./entrance.js";
import {currentUser, leave} from "./session.js";

const dialog = document.getElementById("close-dialog");
const form = dialog.querySelector("form");

document.getElementById("close-account").addEventListener("click", () => dialog.showModal());
document.getElementById("keep-account").addEventListener("click", () => dialog.close());
dialog.addEventListener("close", () => form.reset());
connectForm(({password}) => deleteUser(currentUser().id, password), leave, form);
