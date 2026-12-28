package software.ulpgc.matchservice.architecture.model;

public record Match(String code, String white, String black, String gameId) {

    public static Match createdBy(String player, Color color, String code) {
        return color == Color.White
                ? new Match(code, player, null, null)
                : new Match(code, null, player, null);
    }

    public Match joinedBy(String player, String gameId) {
        return white == null
                ? new Match(code, player, black, gameId)
                : new Match(code, white, player, gameId);
    }

    public boolean isFull() {
        return white != null && black != null;
    }

    public boolean has(String player) {
        return player.equals(white) || player.equals(black);
    }

    public Color colorOf(String player) {
        return player.equals(white) ? Color.White : Color.Black;
    }
}
