import {currentPlayer, leave} from "./session.js";

if (!currentPlayer()) leave();
document.getElementById("player-name").textContent = currentPlayer();
document.getElementById("leave").addEventListener("click", leave);
