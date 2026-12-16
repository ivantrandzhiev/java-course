package bg.sofia.uni.fmi.mjt.boardgames.model;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardGameTest {

    private static final String VALID_LINE = " 42 ; Example Game ; 2020 ; 2 ; 4 ; 60 ; 12 ; 100 ; 8,5 ; 3 ; 2,5 ; 200 ; "
                    + "Dice Rolling, , Card Drafting, Dice Rolling ; Family Games, Strategy Games ";

    @Test
    void testOfWithValidLine() {
        BoardGame game = BoardGame.of(VALID_LINE);

        BoardGame expected = new BoardGame(
                42, "Example Game", 2020, 2, 4, 60, 12, 100,
                8.5, 3, 2.5, 200,
                Set.of("Dice Rolling", "Card Drafting"),
                Set.of("Family Games", "Strategy Games")
        );

        assertEquals(expected, game, "All game fields should be parsed correctly");
    }

    @Test
    void testOfWithEmptyMechanicsAndDomains() {
        BoardGame game = BoardGame.of("1;Game;2020;2;4;60;12;100;8,5;1;2,5;200;;");

        assertTrue(game.mechanics().isEmpty(), "Mechanics should be empty");
        assertTrue(game.domains().isEmpty(), "Domains should be empty");
    }

    @Test
    void testOfWithNegativeYearAndZeroValues() {
        BoardGame game = BoardGame.of("1;Ancient Game;-100;0;0;0;0;0;0;1;0;0;;");

        assertEquals(-100, game.yearPublished(), "Negative years should be allowed");
        assertEquals(0, game.minPlayers(), "Zero players should be allowed");
        assertEquals(0.0, game.ratingAverage(), "Zero rating should be allowed");
    }

    @Test
    void testOfRejectsNullAndBlankLines() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(null), "Null line should be rejected");

        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(""), "Empty line should be rejected");

        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of("   "), "Blank line should be rejected");
    }

    @Test
    void testOfWithIncorrectFieldCount() {
        assertThrows(IllegalArgumentException.class, () -> BoardGame.of("1;Game;2020"),
                "Lines with missing fields should be rejected");

        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(VALID_LINE + ";extra"),
                "Lines with additional fields should be rejected");
    }

    @Test
    void testOfWithMissingRequiredFields() {
        assertInvalidField(0, "");
        assertInvalidField(1, " ");
        assertInvalidField(2, "");
        assertInvalidField(8, "");
    }

    @Test
    void testOfWithInvalidIntegerValues() {
        assertInvalidField(0, "0");
        assertInvalidField(0, "-1");
        assertInvalidField(2, "invalid");
        assertInvalidField(3, "-1");
        assertInvalidField(4, "-1");
        assertInvalidField(5, "-1");
        assertInvalidField(6, "-1");
        assertInvalidField(7, "-1");
        assertInvalidField(9, "0");
        assertInvalidField(9, "-1");
        assertInvalidField(11, "-1");
    }

    @Test
    void testOfWithInvalidRating() {
        assertInvalidField(8, "-1");
        assertInvalidField(8, "10,1");
        assertInvalidField(8, "NaN");
        assertInvalidField(8, "Infinity");
        assertInvalidField(8, "invalid");
    }

    @Test
    void testOfWithInvalidComplexity() {
        assertInvalidField(10, "-1");
        assertInvalidField(10, "5,1");
        assertInvalidField(10, "NaN");
        assertInvalidField(10, "Infinity");
    }

    @Test
    void testOfWithMaximumRatingAndComplexity() {
        BoardGame game = BoardGame.of("1;Game;2020;2;4;60;12;100;10;1;5;200;;");

        assertEquals(10.0, game.ratingAverage(), "Maximum rating should be allowed");
        assertEquals(5.0, game.complexityAverage(), "Maximum complexity should be allowed");
    }

    @Test
    void testConstructorDefensiveCopy() {
        Set<String> mechanics = new HashSet<>(Set.of("Dice Rolling"));
        Set<String> domains = new HashSet<>(Set.of("Strategy Games"));

        BoardGame game = new BoardGame(
                1, "Game", 2020, 2, 4, 60, 12, 100,
                8.0, 1, 2.0, 200, mechanics, domains
        );

        mechanics.clear();
        domains.clear();

        assertEquals(Set.of("Dice Rolling"), game.mechanics(),
                "Changes to original mechanics should not affect the game");

        assertEquals(Set.of("Strategy Games"), game.domains(),
                "Changes to original domains should not affect the game");
    }

    @Test
    void testCollectionsAreUnmodifiable() {
        BoardGame game = BoardGame.of(VALID_LINE);

        assertThrows(UnsupportedOperationException.class, () -> game.mechanics().add("Trading"),
                "Mechanics should be unmodifiable");

        assertThrows(UnsupportedOperationException.class, () -> game.domains().clear(),
                "Domains should be unmodifiable");
    }

    private void assertInvalidField(int index, String value) {
        String[] fields = VALID_LINE.split(";", -1);
        fields[index] = value;

        String line = String.join(";", fields);

        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(line),
                "Invalid value at field index " + index + " should be rejected");
    }
}