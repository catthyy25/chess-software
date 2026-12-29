import {isSpectator} from "./session.js";

if (isSpectator()) location.replace("/watch.html");
