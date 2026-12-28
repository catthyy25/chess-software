package software.ulpgc.matchservice.architecture.model;

public enum Color {
    White, Black;

    public Color rival() {
        return this == White ? Black : White;
    }
}
