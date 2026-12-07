package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.gameservice.architecture.model.Game;
import software.ulpgc.gameservice.architecture.model.Move;
import software.ulpgc.gameservice.architecture.model.Position;
import software.ulpgc.gameservice.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class GameObserverTest {
    private final List<Game> notified = new ArrayList<>();

    @Test
    @DisplayName("Al mover, el observador recibe la partida nueva")
    void shouldNotifyObserverWithNewGame() {
        Game game = new Game(List.of(Position.initial())).add(notified::add);
        Game next = game.with(Position.initial().apply(new Move(Square.of("e2"), Square.of("e4"))));
        assertThat(notified).containsExactly(next);
    }

    @Test
    @DisplayName("El observador sigue avisando en los siguientes movimientos")
    void shouldKeepObserverAfterMove() {
        Game game = new Game(List.of(Position.initial())).add(notified::add);
        Game first = game.with(game.last().apply(new Move(Square.of("e2"), Square.of("e4"))));
        Game second = first.with(first.last().apply(new Move(Square.of("e7"), Square.of("e5"))));
        assertThat(notified).containsExactly(first, second);
    }

    @Test
    @DisplayName("Si no se mueve, no se avisa a nadie")
    void shouldNotNotifyWithoutMove() {
        new Game(List.of(Position.initial())).add(notified::add);
        assertThat(notified).isEmpty();
    }
}