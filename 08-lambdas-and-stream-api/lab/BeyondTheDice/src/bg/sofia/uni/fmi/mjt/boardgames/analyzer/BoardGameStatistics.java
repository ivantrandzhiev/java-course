package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameComparators.BY_RATING;

final class BoardGameStatistics {

    private BoardGameStatistics() {
    }

    static Map<String, Double> calculateAverageRatingByDomain(List<BoardGame> games) {
        return gamesByDomain(games)
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.averagingDouble(entry -> entry.getValue().ratingAverage())
                ));
    }

    static Map<Integer, BoardGame> findHighestRatedGameByYear(List<BoardGame> games) {
        return games.stream()
                .collect(Collectors.toMap(
                        BoardGame::yearPublished,
                        game -> game,
                        BinaryOperator.minBy(BY_RATING)
                ));
    }

    static Map<String, Map<String, Long>> calculateMechanicFrequencyByDomain(List<BoardGame> games) {

        return gamesByDomain(games)
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.flatMapping(
                                entry -> entry.getValue().mechanics().stream(),
                                Collectors.groupingBy(
                                        mechanic -> mechanic,
                                        Collectors.counting()
                                )
                        )
                ));
    }

    private static Stream<Map.Entry<String, BoardGame>> gamesByDomain(List<BoardGame> games) {

        return games.stream()
                .flatMap(game -> game.domains().stream()
                        .map(domain -> Map.entry(domain, game)));
    }
}