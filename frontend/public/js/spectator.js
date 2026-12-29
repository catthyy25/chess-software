import {isSpectator} from "./session.js";

if (isSpectator()) document.querySelectorAll("[data-only=player]").forEach(element => element.hidden = true);
