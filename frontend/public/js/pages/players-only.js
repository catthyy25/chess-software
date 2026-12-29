import {isSpectator} from "../architecture/model/user.js";
import {session} from "../services.js";

if (isSpectator(session.current())) location.replace("/watch.html");
