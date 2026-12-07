package software.ulpgc.gameservice.architecture.observers;

import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.ports.GameStore;
import software.ulpgc.gameservice.architecture.ports.serialization.GameSerializer;

public class GameSaver implements Game.Observer {
    private final String id;
    private final GameStore store;
    private final GameSerializer serializer;

    public GameSaver(String id, GameStore store, GameSerializer serializer) {
        this.id = id;
        this.store = store;
        this.serializer = serializer;
    }

    @Override
    public void gameChanged(Game game){
        store.save(id, serializer.serialize(game));
    }
}
