import {watchGameOperation} from "../architecture/operations/rooms.js";
import {connectForm} from "../infrastructure/adapters/ui/form.js";
import {goToGame} from "../infrastructure/adapters/ui/navigation.js";
import {matches} from "../services.js";

connectForm(watchGameOperation(matches), goToGame);
