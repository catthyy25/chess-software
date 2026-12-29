import {loginOperation} from "../architecture/operations/account.js";
import {connectForm} from "../infrastructure/adapters/ui/form.js";
import {goToMenu} from "../infrastructure/adapters/ui/navigation.js";
import {session, users} from "../services.js";

connectForm(loginOperation(users, session), goToMenu);
