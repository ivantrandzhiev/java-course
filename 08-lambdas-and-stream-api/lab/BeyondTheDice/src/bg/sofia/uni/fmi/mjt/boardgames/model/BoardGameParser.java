package bg.sofia.uni.fmi.mjt.boardgames.model;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

final class BoardGameParser {

    private static final int FIELD_COUNT = 14;

    private static final int ID_INDEX = 0;
    private static final int NAME_INDEX = 1;
    private static final int YEAR_INDEX = 2;
    private static final int MIN_PLAYERS_INDEX = 3;
    private static final int MAX_PLAYERS_INDEX = 4;
    private static final int PLAY_TIME_INDEX = 5;
    private static final int MIN_AGE_INDEX = 6;
    private static final int USERS_RATED_INDEX = 7;
    private static final int RATING_INDEX = 8;
    private static final int RANK_INDEX = 9;
    private static final int COMPLEXITY_INDEX = 10;
    private static final int OWNED_USERS_INDEX = 11;
    private static final int MECHANICS_INDEX = 12;
    private static final int DOMAINS_INDEX = 13;

    private static final double MAX_RATING = 10.0;
    private static final double MAX_COMPLEXITY = 5.0;

    private BoardGameParser() {
    }

    static BoardGame parse(String line) {
        String[] fields = parseFields(line);

        return new BoardGame(
                parseIntAtLeast(fields[ID_INDEX], "ID", 1),
                parseName(fields[NAME_INDEX]),
                parseInt(fields[YEAR_INDEX], "Year published"),
                parseIntAtLeast(fields[MIN_PLAYERS_INDEX], "Min players", 0),
                parseIntAtLeast(fields[MAX_PLAYERS_INDEX], "Max players", 0),
                parseIntAtLeast(fields[PLAY_TIME_INDEX], "Play time", 0),
                parseIntAtLeast(fields[MIN_AGE_INDEX], "Min age", 0),
                parseIntAtLeast(fields[USERS_RATED_INDEX], "Users rated", 0),
                parseDoubleInRange(fields[RATING_INDEX], "Rating", MAX_RATING),
                parseIntAtLeast(fields[RANK_INDEX], "BGG rank", 1),
                parseDoubleInRange(fields[COMPLEXITY_INDEX], "Complexity", MAX_COMPLEXITY),
                parseIntAtLeast(fields[OWNED_USERS_INDEX], "Owned users", 0),
                parseSet(fields[MECHANICS_INDEX]),
                parseSet(fields[DOMAINS_INDEX])
        );
    }

    private static String[] parseFields(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Line cannot be null or blank");
        }

        String[] fields = line.split(";", -1);

        if (fields.length != FIELD_COUNT) {
            throw new IllegalArgumentException("Line must contain exactly 14 fields");
        }

        return Arrays.stream(fields)
                .map(String::strip)
                .toArray(String[]::new);
    }

    private static String parseName(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Game name cannot be blank");
        }

        return name;
    }

    private static int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be an integer", e);
        }
    }

    private static int parseIntAtLeast(String value, String fieldName, int minimum) {
        int number = parseInt(value, fieldName);

        if (number < minimum) {
            throw new IllegalArgumentException(fieldName + " must be at least " + minimum);
        }

        return number;
    }

    private static double parseDoubleInRange(String value, String fieldName, double max) {
        double number;

        try {
            number = Double.parseDouble(value.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number", e);
        }

        if (!Double.isFinite(number) || number < 0 || number > max) {
            throw new IllegalArgumentException(fieldName + " must be between 0 and " + max);
        }

        return number;
    }

    private static Set<String> parseSet(String value) {
        return Arrays.stream(value.split(","))
                .map(String::strip)
                .filter(element -> !element.isEmpty())
                .collect(Collectors.toSet());
    }
}
