package software.ulpgc.gameservice.architecture.model;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

public class Game implements Iterable<Position> {
    private final List<Position> positions;
    private final List<Observer> observers;

    public Game(List<Position> positions) {
        this.positions = positions;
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

    public Game add(Observer observer){
        observers.add(observer);
        return this;
    }

    public Game with(Position position) {
        Game next = new Game(Stream.concat(positions.stream(), Stream.of(position)).toList());
        observers.forEach(next::add);
        observers.forEach(o -> o.gameChanged(next));
        return next;
    }

    public interface Observer {
        void gameChanged(Game game);
    }
}