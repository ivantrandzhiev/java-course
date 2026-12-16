package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardGameAnalyzerImplTest {

    private static final BoardGame ALPHA = new BoardGame(
            1, "Alpha", 2020, 2, 4, 60, 12, 100,
            8.0, 5, 2.0, 500,
            Set.of("Dice", "Cards"), Set.of("Strategy", "Family")
    );

    private static final BoardGame BETA = new BoardGame(
            2, "Beta", 2020, 2, 4, 45, 10, 200,
            8.0, 3, 2.0, 500,
            Set.of("Dice", "Cards"), Set.of("Strategy")
    );

    private static final BoardGame GAMMA = new BoardGame(
            3, "Gamma", 2020, 4, 6, 60, 12, 200,
            8.0, 3, 3.0, 500,
            Set.of("Dice"), Set.of("Family")
    );

    private static final BoardGame DELTA = new BoardGame(
            4, "Delta", 2021, 5, 6, 75, 14, 500,
            9.0, 1, 4.0, 100,
            Set.of("Dice", "Cards", "Trading"), Set.of("Strategy", "Family")
    );

    private static final BoardGame EPSILON = new BoardGame(
            5, "Epsilon", 2021, 2, 4, 90, 8, 1000,
            7.0, 2, 1.0, 1000,
            Set.of("Trading"), Set.of("Strategy")
    );

    private static final BoardGame ZETA = new BoardGame(
            6, "Zeta", 2022, 1, 2, 30, 0, 0,
            0.0, 4, 0.0, 0,
            Set.of(), Set.of("Abstract")
    );

    private static final BoardGame ETA = new BoardGame(
            7, "Eta", 2022, 4, 4, 30, 13, 2,
            6.0, 3, 1.0, 100,
            Set.of(), Set.of()
    );

    private static final BoardGame THETA = new BoardGame(
            8, "Theta", 2023, 1, 2, 20, 0, 1,
            6.0, 3, 1.0, 1,
            Set.of("Cards"), Set.of()
    );

    private static final List<BoardGame> GAMES = List.of(
            GAMMA, ALPHA, EPSILON, DELTA, ETA, ZETA, BETA, THETA
    );

    private final BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(GAMES);

    @Test
    void testConstructorWithNullGames() {
        assertThrows(IllegalArgumentException.class, () -> new BoardGameAnalyzerImpl(null),
                "Null game list should be rejected");
    }

    @Test
    void testConstructorDefensiveCopy() {
        List<BoardGame> games = new ArrayList<>(GAMES);
        BoardGameAnalyzer localAnalyzer = new BoardGameAnalyzerImpl(games);

        games.clear();

        assertEquals(GAMES, localAnalyzer.allGames(),
                "Changes to original list should not affect the analyzer");
    }

    @Test
    void testAllGamesPreservesOriginalOrder() {
        assertEquals(GAMES, analyzer.allGames(), "All games should be returned in their original order");
    }

    @Test
    void testAllGamesIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> analyzer.allGames().clear(),
                "The returned game list should be unmodifiable");
    }

    @Test
    void testAllMechanics() {
        assertEquals(
                Set.of("Dice", "Cards", "Trading"), analyzer.allMechanics(),
                "All unique mechanics should be returned");
    }

    @Test
    void testAllMechanicsIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> analyzer.allMechanics().add("New mechanic"),
                "The returned mechanics set should be unmodifiable");
    }

    @Test
    void testFindSuitableGames() {
        assertEquals(List.of(BETA, GAMMA, ALPHA),
                analyzer.findSuitableGames(4, 60, 12),
                "Suitable games should be sorted by rank and then by ID"
        );
    }

    @Test
    void testFindSuitableGamesWithNoMatches() {
        assertTrue(analyzer.findSuitableGames(100, 10, 5).isEmpty(),
                "No suitable games should be returned");
    }

    @Test
    void testFindSuitableGamesWithInvalidArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findSuitableGames(0, 60, 12),
                "Non-positive player count should be rejected");

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findSuitableGames(4, 0, 12),
                "Non-positive play time should be rejected");

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findSuitableGames(4, 60, -1),
                "Negative player age should be rejected");
    }

    @Test
    void testTopNMostOwnedGames() {
        assertEquals(List.of(EPSILON, BETA, GAMMA, ALPHA), analyzer.topNMostOwnedGames(4),
                "Games should be sorted by owners, rank and ID");
    }

    @Test
    void testTopNMostOwnedGamesWithLimitGreaterThanSize() {
        assertEquals(List.of(EPSILON, BETA, GAMMA, ALPHA, DELTA, ETA, THETA, ZETA),
                analyzer.topNMostOwnedGames(100),
                "All games should be returned when the limit exceeds the dataset size"
        );
    }

    @Test
    void testTopNMostOwnedGamesWithZeroLimit() {
        assertTrue(analyzer.topNMostOwnedGames(0).isEmpty(), "Zero limit should produce an empty list");
    }

    @Test
    void testTopNMostOwnedGamesWithNegativeLimit() {
        assertThrows(IllegalArgumentException.class, () -> analyzer.topNMostOwnedGames(-1),
                "Negative limit should be rejected");
    }

    @Test
    void testAverageRatingByDomain() {
        Map<String, Double> expected = Map.of(
                "Strategy", 8.0,
                "Family", 25.0 / 3,
                "Abstract", 0.0
        );

        assertEquals(expected, analyzer.averageRatingByDomain(),
                "Average ratings should be calculated for each domain");
    }

    @Test
    void testHighestRatedGameByYear() {
        Map<Integer, BoardGame> expected = Map.of(
                2020, BETA,
                2021, DELTA,
                2022, ETA,
                2023, THETA
        );

        assertEquals(expected, analyzer.highestRatedGameByYear(),
                "Best games should be selected by rating, users rated and ID");
    }

    @Test
    void testMechanicFrequencyByDomain() {
        Map<String, Map<String, Long>> expected = Map.of(
                "Strategy", Map.of(
                        "Dice", 3L,
                        "Cards", 3L,
                        "Trading", 2L
                ),
                "Family", Map.of(
                        "Dice", 3L,
                        "Cards", 2L,
                        "Trading", 1L
                ),
                "Abstract", Map.of()
        );

        assertEquals(expected, analyzer.mechanicFrequencyByDomain(),
                "Mechanics should be counted correctly for each domain");
    }

    @Test
    void testFindGamesWithCustomPredicateAndComparator() {
        List<BoardGame> result = analyzer.findGames(game -> game.ratingAverage() >= 8.0,
                Comparator.comparingInt(BoardGame::id)
        );

        assertEquals(List.of(ALPHA, BETA, GAMMA, DELTA), result,
                "Games should be filtered and sorted using the supplied arguments");
    }

    @Test
    void testFindGamesPreservesOrderForEqualElements() {
        List<BoardGame> result = analyzer.findGames(game -> game.ratingAverage() == 8.0,
                Comparator.comparingDouble(BoardGame::ratingAverage)
        );

        assertEquals(List.of(GAMMA, ALPHA, BETA), result,
                "Equal elements should preserve their original relative order");
    }

    @Test
    void testFindGamesWithInvalidArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findGames(null, Comparator.comparingInt(BoardGame::id)),
                "Null predicate should be rejected");

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findGames(game -> true, null),
                "Null comparator should be rejected");
    }

    @Test
    void testRecommendSimilarGames() {
        assertEquals(
                List.of(BETA, ALPHA, EPSILON, GAMMA, THETA),
                analyzer.recommendSimilarGames(DELTA.id(), 10),
                "Recommendations should be sorted by similarity, rank and ID"
        );
    }

    @Test
    void testRecommendSimilarGamesWithLimitedResults() {
        assertEquals(List.of(BETA, DELTA), analyzer.recommendSimilarGames(ALPHA.id(), 2),
                "Only the requested number of recommendations should be returned"
        );
    }

    @Test
    void testRecommendSimilarGamesWithEmptyMechanics() {
        assertTrue(analyzer.recommendSimilarGames(ZETA.id(), 10).isEmpty(),
                "Games without mechanics should have no recommendations");
    }

    @Test
    void testRecommendSimilarGamesWithZeroLimit() {
        assertTrue(analyzer.recommendSimilarGames(ALPHA.id(), 0).isEmpty(),
                "Zero limit should produce an empty list"
        );
    }

    @Test
    void testRecommendSimilarGamesWithInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> analyzer.recommendSimilarGames(ALPHA.id(), -1),
                "Negative limit should be rejected");

        assertThrows(IllegalArgumentException.class, () -> analyzer.recommendSimilarGames(999, 5),
                "Unknown game ID should be rejected");

        assertThrows(IllegalArgumentException.class, () -> analyzer.recommendSimilarGames(999, 0),
                "Unknown game ID should be rejected even with zero limit");
    }

    @Test
    void testAnalyzerWithEmptyDataset() {
        BoardGameAnalyzer emptyAnalyzer = new BoardGameAnalyzerImpl(List.of());

        assertTrue(emptyAnalyzer.allGames().isEmpty(), "Game list should be empty");

        assertTrue(emptyAnalyzer.allMechanics().isEmpty(), "Mechanics should be empty");

        assertTrue(emptyAnalyzer.findSuitableGames(4, 60, 12).isEmpty(),
                "Suitable games should be empty");

        assertTrue(emptyAnalyzer.topNMostOwnedGames(5).isEmpty(), "Most owned games should be empty");

        assertTrue(emptyAnalyzer.averageRatingByDomain().isEmpty(), "Average ratings should be empty");

        assertTrue(emptyAnalyzer.highestRatedGameByYear().isEmpty(), "Highest rated games should be empty");

        assertTrue(emptyAnalyzer.mechanicFrequencyByDomain().isEmpty(), "Mechanic frequencies should be empty");
    }
}