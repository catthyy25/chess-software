package software.ulpgc.gameservice.architecture.model;

import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

public class Game implements Iterable<Position> {
    private final List<Position> positions;

    public Game(List<Position> positions) {
        this.positions = positions;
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

    public Game with(Position position) {
        return new Game(Stream.concat(positions.stream(), Stream.of(position)).toList());
    }
}