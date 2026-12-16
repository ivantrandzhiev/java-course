package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import static bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameComparators.BY_RANK_THEN_ID;

final class BoardGameRecommender {

    private static final Comparator<Similarity> BY_SIMILARITY = Comparator
            .comparingDouble(Similarity::score)
            .reversed()
            .thenComparing(Similarity::game, BY_RANK_THEN_ID);

    private BoardGameRecommender() {
    }

    static List<BoardGame> findSimilarGames(List<BoardGame> games, int gameId, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N cannot be negative");
        }

        BoardGame reference = findGameById(games, gameId);

        if (n == 0) {
            return List.of();
        }

        return games.stream()
                .filter(game -> game.id() != gameId)
                .map(game -> new Similarity(
                        game, calculateSimilarity(reference.mechanics(), game.mechanics())))
                .filter(similarity -> similarity.score() > 0)
                .sorted(BY_SIMILARITY)
                .limit(n)
                .map(Similarity::game)
                .toList();
    }

    private static BoardGame findGameById(List<BoardGame> games, int gameId) {
        return games.stream()
                .filter(game -> game.id() == gameId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Game with ID " + gameId + " does not exist"));
    }

    private static double calculateSimilarity(Set<String> first, Set<String> second) {
        long intersection = first.stream()
                .filter(second::contains)
                .count();

        long union = first.size() + (long) second.size() - intersection;

        return union == 0 ? 0.0 : (double) intersection / union;
    }
}
