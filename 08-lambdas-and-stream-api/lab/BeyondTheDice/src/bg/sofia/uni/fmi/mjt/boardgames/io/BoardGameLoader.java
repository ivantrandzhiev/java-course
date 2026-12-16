package bg.sofia.uni.fmi.mjt.boardgames.io;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.stream.Stream;

public final class BoardGameLoader {

    private BoardGameLoader() {
    }

    public static List<BoardGame> load(Reader reader) throws IOException {
        if (reader == null) {
            throw new IllegalArgumentException("Reader cannot be null");
        }

        BufferedReader bufferedReader = new BufferedReader(reader);

        try {
            return bufferedReader.lines()
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .flatMap(BoardGameLoader::parseValidGame)
                    .toList();
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    private static Stream<BoardGame> parseValidGame(String line) {
        try {
            return Stream.of(BoardGame.of(line));
        } catch (IllegalArgumentException e) {
            return Stream.empty();
        }
    }
}
