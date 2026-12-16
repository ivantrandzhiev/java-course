package bg.sofia.uni.fmi.mjt.boardgames.model;

import java.util.Set;

import static bg.sofia.uni.fmi.mjt.boardgames.model.BoardGameParser.parse;

public record BoardGame(
        int id,
        String name,
        int yearPublished,
        int minPlayers,
        int maxPlayers,
        int playTime,
        int minAge,
        int usersRated,
        double ratingAverage,
        int bggRank,
        double complexityAverage,
        int ownedUsers,
        Set<String> mechanics,
        Set<String> domains
) {
    public BoardGame {
        mechanics = Set.copyOf(mechanics);
        domains = Set.copyOf(domains);
    }

    public static BoardGame of(String line) {
        return parse(line);
    }
}