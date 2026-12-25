import {createGuest} from "./api.js";
import {enterWith} from "./entrance.js";

const guest = document.getElementById("guest");
guest.addEventListener("click", () => enterWith(createGuest, guest, document.getElementById("error")));
