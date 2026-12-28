package tests;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.model.Color;
import software.ulpgc.matchservice.architecture.operations.Response;
import software.ulpgc.matchservice.architecture.ports.GameGateway;

import java.util.ArrayList;
import java.util.List;

public class InMemoryGameGateway implements GameGateway {
    private final List<String> received = new ArrayList<>();
    private String status = "playing";
    private int answer = 200;

    @Override
    public String create() {
        return "game-1";
    }

    @Override
    public UseCase.Output move(String gameId, String move, Color color) {
        return answer(gameId + " " + move + " " + color);
    }

    @Override
    public UseCase.Output resign(String gameId, Color color) {
        return answer(gameId + " resign " + color);
    }

    @Override
    public String status(String gameId) {
        return status;
    }

    public void reach(String status) {
        this.status = status;
    }

    public void reject() {
        answer = 400;
    }

    public List<String> received() {
        return received;
    }

    private UseCase.Output answer(String request) {
        received.add(request);
        return new Response(answer, request.getBytes());
    }
}
