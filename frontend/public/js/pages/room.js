import {createRoomOperation} from "../architecture/operations/rooms.js";
import {rememberTheme} from "../infrastructure/adapters/storage/theme.js";
import {connectForm} from "../infrastructure/adapters/ui/form.js";
import {goToWaiting} from "../infrastructure/adapters/ui/navigation.js";
import {keys, matches, session} from "../services.js";

const createRoom = createRoomOperation(matches, session, keys);

connectForm(fields => {
    rememberTheme(fields.theme);
    return createRoom(fields);
}, goToWaiting);
