import {closeAccountOperation} from "../architecture/operations/account.js";
import {connectForm} from "../infrastructure/adapters/ui/form.js";
import {goHome} from "../infrastructure/adapters/ui/navigation.js";
import {session, users} from "../services.js";

const dialog = document.getElementById("close-dialog");
const form = dialog.querySelector("form");

document.getElementById("close-account").addEventListener("click", () => dialog.showModal());
document.getElementById("keep-account").addEventListener("click", () => dialog.close());
dialog.addEventListener("close", () => form.reset());
connectForm(closeAccountOperation(users, session), goHome, form);
