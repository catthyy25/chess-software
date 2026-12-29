package software.ulpgc.gameservice.architecture.model.board;

import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public record Square(File file, Rank rank) {

    public static Square of(String value) {
        return new Square(fileIn(value), rankIn(value));
    }

    public static Square of(int file, int rank) {
        return new Square(File.values()[file], Rank.values()[rank]);
    }

    private static File fileIn(String value) {
        return fileIn(value.charAt(0));
    }

    private static File fileIn(char c) {
        return Arrays.stream(File.values()).filter(file -> file.symbol() == c).findFirst().orElseThrow();
    }

    private static Rank rankIn(String value) {
        return rankIn(value.charAt(1));
    }

    private static Rank rankIn(char c) {
        return Arrays.stream(Rank.values()).filter(rank -> rank.symbol() == c).findFirst().orElseThrow();
    }

    public static Square towards(Square from, Square to) {
        return Square.of(from.fileIndex() + Integer.compare(to.fileIndex(), from.fileIndex()),
                from.rankIndex() + Integer.compare(to.rankIndex(), from.rankIndex()));
    }

    private int fileIndex() {
        return file.ordinal();
    }

    private int rankIndex() {
        return rank.ordinal();
    }

    public boolean isLastRank() {
        return rank.ordinal() == 0 || rank.ordinal() == 7;
    }

    public String name() {
        return "" + file.symbol() + rank.symbol();
    }

    public static Stream<Square> all() {
        return IntStream.range(0, 64).mapToObj(index -> Square.of(index % 8, index / 8));
    }
}
