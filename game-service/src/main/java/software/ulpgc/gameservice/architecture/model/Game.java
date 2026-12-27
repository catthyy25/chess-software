package software.ulpgc.gameservice.architecture.model;

import org.jetbrains.annotations.NotNull;
import software.ulpgc.gameservice.architecture.model.board.Color;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class Game implements Iterable<Position> {
    private final List<Position> positions;
    private final Optional<Color> resigned;
    private final List<Observer> observers;

    public Game(List<Position> positions) {
        this(positions, Optional.empty());
    }

    public Game(List<Position> positions, Optional<Color> resigned) {
        this.positions = positions;
        this.resigned = resigned;
        this.observers = new ArrayList<>();
    }

    @NotNull
    @Override
    public Iterator<Position> iterator() {
        return positions.iterator();
    }

    public Stream<Position> stream() {
        return positions.stream();
    }

    public Position last() {
        return positions.get(positions.size()-1);
    }

    public Optional<Color> resigned() {
        return resigned;
    }

    public Game add(Observer observer){
        observers.add(observer);
        return this;
    }

    public Game with(Position position) {
        return notifying(new Game(Stream.concat(positions.stream(), Stream.of(position)).toList()));
    }

    public Game resign() {
        return notifying(new Game(positions, Optional.of(last().state().side())));
    }

    private Game notifying(Game next) {
        observers.forEach(next::add);
        observers.forEach(o -> o.gameChanged(next));
        return next;
    }

    public interface Observer {
        void gameChanged(Game game);
    }
}