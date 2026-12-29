import {isSpectator} from "../architecture/model/user.js";
import {session} from "../services.js";

if (isSpectator(session.current())) document.querySelectorAll("[data-only=player]").forEach(element => element.hidden = true);
