package software.ulpgc.matchservice.architecture.model;

public record Match(String code, String white, String black, String gameId, Result result, String endedAt) {

    public static Match createdBy(String player, Color color, String code) {
        return color == Color.White
                ? new Match(code, player, null, null, null, null)
                : new Match(code, null, player, null, null, null);
    }

    public Match joinedBy(String player, String gameId) {
        return white == null
                ? new Match(code, player, black, gameId, null, null)
                : new Match(code, white, player, gameId, null, null);
    }

    public Match endedWith(Result result, String endedAt) {
        return new Match(code, white, black, gameId, result, endedAt);
    }

    public boolean isFinished() {
        return result != null;
    }

    public boolean isFull() {
        return white != null && black != null;
    }

    public boolean has(String player) {
        return player.equals(white) || player.equals(black);
    }

    public String rivalOf(String player) {
        return player.equals(white) ? black : white;
    }

    public Color colorOf(String player) {
        return player.equals(white) ? Color.White : Color.Black;
    }
}
