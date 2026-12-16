package bg.sofia.uni.fmi.mjt.boardgames.io;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardGameLoaderTest {

    private static final String HEADER = "ID;Name;Year Published;Min Players;Max Players;Play Time;Min Age;"
            + "Users Rated;Rating Average;BGG Rank;Complexity Average;"
            + "Owned Users;Mechanics;Domains";

    private static final String FIRST_GAME =
            "1;First Game;2020;2;4;60;12;100;8,5;1;2,5;200;Dice Rolling;Strategy Games";

    private static final String SECOND_GAME =
            "2;Second Game;2021;2;6;45;8;150;7,5;2;1,5;300;Trading;Family Games";

    @Test
    void testLoadWithValidGames() throws IOException {
        StringReader reader = new StringReader(HEADER + "\n" + FIRST_GAME + "\n" + SECOND_GAME);

        List<BoardGame> games = BoardGameLoader.load(reader);

        assertEquals(List.of(BoardGame.of(FIRST_GAME), BoardGame.of(SECOND_GAME)), games,
                "All valid games should be loaded in their original order"
        );
    }

    @Test
    void testLoadSkipsInvalidAndBlankLines() throws IOException {
        StringReader reader = new StringReader(HEADER + "\n" + SECOND_GAME + "\n\n"
                + "invalid line\n   \n" + FIRST_GAME);

        List<BoardGame> games = BoardGameLoader.load(reader);

        assertEquals(List.of(BoardGame.of(SECOND_GAME), BoardGame.of(FIRST_GAME)), games,
                "Invalid and blank lines should be skipped"
        );
    }

    @Test
    void testLoadSkipsFirstLine() throws IOException {
        StringReader reader = new StringReader(FIRST_GAME + "\n" + SECOND_GAME);

        assertEquals(List.of(BoardGame.of(SECOND_GAME)), BoardGameLoader.load(reader),
                "The first line should always be skipped"
        );
    }

    @Test
    void testLoadWithEmptyReader() throws IOException {
        assertTrue(BoardGameLoader.load(new StringReader("")).isEmpty(),
                "Empty reader should produce an empty list");
    }

    @Test
    void testLoadWithoutValidGames() throws IOException {
        StringReader reader = new StringReader(HEADER + "\ninvalid line\n");

        assertTrue(BoardGameLoader.load(reader).isEmpty(),
                "Dataset without valid games should produce an empty list"
        );
    }

    @Test
    void testLoadWithNullReader() {
        assertThrows(IllegalArgumentException.class, () -> BoardGameLoader.load(null),
                "Null reader should be rejected");
    }

    @Test
    void testLoadDoesNotCloseReader() throws IOException {
        StringReader reader = new StringReader(HEADER + "\n" + FIRST_GAME);

        BoardGameLoader.load(reader);

        assertEquals(-1, reader.read(), "Reader should remain open after loading");

        reader.close();
    }

    @Test
    void testLoadPropagatesIOException() {
        StringReader reader = new StringReader(HEADER);
        reader.close();

        assertThrows(IOException.class, () -> BoardGameLoader.load(reader),
                "I/O errors should be propagated as IOException");
    }
}