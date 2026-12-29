package software.ulpgc.matchservice.architecture.operations;

import software.ulpgc.matchservice.architecture.UseCase;
import software.ulpgc.matchservice.architecture.domain.CodeGenerator;
import software.ulpgc.matchservice.architecture.domain.ColorChooser;
import software.ulpgc.matchservice.architecture.domain.SeatKeys;
import software.ulpgc.matchservice.architecture.model.Match;
import software.ulpgc.matchservice.architecture.ports.MatchStore;
import software.ulpgc.matchservice.architecture.ports.serialization.MatchSerializer;

public class CreateMatchOperation implements UseCase {
    private final MatchStore store;
    private final MatchSerializer serializer;
    private final CodeGenerator codes;
    private final ColorChooser colors;
    private final SeatKeys keys;

    public CreateMatchOperation(MatchStore store, MatchSerializer serializer, CodeGenerator codes, ColorChooser colors, SeatKeys keys) {
        this.store = store;
        this.serializer = serializer;
        this.codes = codes;
        this.colors = colors;
        this.keys = keys;
    }

    @Override
    public Output execute(Input input) {
        String player = input.get("playerId");
        String color = input.get("color");
        if (player == null || player.isBlank()) return new Response(400, "Player is required".getBytes());
        if (!colors.accepts(color)) return new Response(400, "Color must be White, Black or Random".getBytes());
        return new Response(201, create(player, color).getBytes());
    }

    private String create(String player, String color) {
        Match match = Match.createdBy(player, colors.colorFor(color), codes.next());
        store.save(match.code(), serializer.serialize(match));
        return serializer.serialize(match, keys.give(match.code(), player));
    }
}
