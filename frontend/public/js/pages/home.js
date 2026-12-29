import {enterAsGuestOperation} from "../architecture/operations/account.js";
import {submitWith} from "../infrastructure/adapters/ui/form.js";
import {goToMenu} from "../infrastructure/adapters/ui/navigation.js";
import {players, session} from "../services.js";

const guest = document.getElementById("guest");
const enterAsGuest = enterAsGuestOperation(players, session);

guest.addEventListener("click", () => submitWith(enterAsGuest, guest, document.getElementById("error"), goToMenu));
