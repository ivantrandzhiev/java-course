package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameComparators.BY_RANK_THEN_ID;
import static bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameComparators.BY_OWNED_USERS;
import static bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameRecommender.findSimilarGames;
import static bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameStatistics.calculateAverageRatingByDomain;
import static bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameStatistics.findHighestRatedGameByYear;
import static bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameStatistics.calculateMechanicFrequencyByDomain;

public class BoardGameAnalyzerImpl implements BoardGameAnalyzer {

    private final List<BoardGame> games;

    public BoardGameAnalyzerImpl(List<BoardGame> games) {
        if (games == null) {
            throw new IllegalArgumentException("Games cannot be null");
        }

        this.games = List.copyOf(games);
    }

    @Override
    public List<BoardGame> allGames() {
        return games;
    }

    @Override
    public Set<String> allMechanics() {
        return games.stream().flatMap(game -> game.mechanics().stream())
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public List<BoardGame> findSuitableGames(int playerCount, int maxPlayTime, int youngestPlayerAge) {

        validateGroup(playerCount, maxPlayTime, youngestPlayerAge);

        return findGames(game -> playerCount >= game.minPlayers()
                        && playerCount <= game.maxPlayers()
                        && game.playTime() <= maxPlayTime
                        && game.minAge() <= youngestPlayerAge,
                BY_RANK_THEN_ID);
    }

    @Override
    public List<BoardGame> topNMostOwnedGames(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N cannot be negative");
        }

        return games.stream()
                .sorted(BY_OWNED_USERS)
                .limit(n)
                .toList();
    }

    @Override
    public List<BoardGame> findGames(Predicate<BoardGame> filter, Comparator<BoardGame> comparator) {

        if (filter == null) {
            throw new IllegalArgumentException("Filter cannot be null");
        }

        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }

        return games.stream()
                .filter(filter)
                .sorted(comparator)
                .toList();
    }

    private static void validateGroup(int playerCount, int maxPlayTime, int youngestPlayerAge) {

        if (playerCount <= 0) {
            throw new IllegalArgumentException("Player count must be positive");
        }

        if (maxPlayTime <= 0) {
            throw new IllegalArgumentException("Maximum play time must be positive");
        }

        if (youngestPlayerAge < 0) {
            throw new IllegalArgumentException("Player age cannot be negative");
        }
    }

    @Override
    public Map<String, Double> averageRatingByDomain() {
        return calculateAverageRatingByDomain(games);
    }

    @Override
    public Map<Integer, BoardGame> highestRatedGameByYear() {
        return findHighestRatedGameByYear(games);
    }

    @Override
    public Map<String, Map<String, Long>> mechanicFrequencyByDomain() {
        return calculateMechanicFrequencyByDomain(games);
    }

    @Override
    public List<BoardGame> recommendSimilarGames(int gameId, int n) {
        return findSimilarGames(games, gameId, n);
    }
}
