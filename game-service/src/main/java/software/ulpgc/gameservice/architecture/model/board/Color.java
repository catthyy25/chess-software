package software.ulpgc.gameservice.architecture.model.board;

public enum Color {
    White, Black;

    public Color opposite() {
        return this == White ? Black : White;
    }
}
