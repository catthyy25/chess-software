package software.ulpgc.gameservice.architecture.model;

import software.ulpgc.gameservice.architecture.model.board.Color;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class Game implements Iterable<Position> {
    private final List<Position> positions;
    private final Optional<Color> resigned;
    private final List<Observer> observers = new ArrayList<>();

    public Game(List<Position> positions, Optional<Color> resigned) {
        this.positions = positions;
        this.resigned = resigned;
    }

    public static Game initial() {
        return new Game(List.of(Position.initial()), Optional.empty());
    }

    public Game with(Position position) {
        return notifying(new Game(Stream.concat(stream(), Stream.of(position)).toList(), resigned));
    }

    public Game resign(Color loser) {
        return notifying(new Game(positions, Optional.of(loser)));
    }

    public Position last() {
        return positions.getLast();
    }

    public Optional<Color> resigned() {
        return resigned;
    }

    public Stream<Position> stream() {
        return positions.stream();
    }

    @Override
    public Iterator<Position> iterator() {
        return positions.iterator();
    }

    public Game add(Observer observer) {
        observers.add(observer);
        return this;
    }

    private Game notifying(Game next) {
        observers.forEach(next::add);
        observers.forEach(observer -> observer.gameChanged(next));
        return next;
    }

    public interface Observer {
        void gameChanged(Game game);
    }
}
