package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.Comparator;

final class BoardGameComparators {

    static final Comparator<BoardGame> BY_RANK_THEN_ID = Comparator
            .comparingInt(BoardGame::bggRank)
            .thenComparingInt(BoardGame::id);

    static final Comparator<BoardGame> BY_OWNED_USERS = Comparator
            .comparingInt(BoardGame::ownedUsers)
            .reversed()
            .thenComparing(BY_RANK_THEN_ID);

    static final Comparator<BoardGame> BY_RATING = Comparator
            .comparingDouble(BoardGame::ratingAverage)
            .reversed()
            .thenComparing(Comparator.comparingInt(BoardGame::usersRated).reversed())
            .thenComparingInt(BoardGame::id);

    private BoardGameComparators() {
    }
}