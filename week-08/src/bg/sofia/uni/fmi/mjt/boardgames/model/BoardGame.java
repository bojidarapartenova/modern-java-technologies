package bg.sofia.uni.fmi.mjt.boardgames.model;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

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
    private static final int FIELDS_COUNT = 14;

    private static final int ID_INDEX = 0;
    private static final int NAME_INDEX = 1;
    private static final int YEAR_PUBLISHED_INDEX = 2;
    private static final int MIN_PLAYERS_INDEX = 3;
    private static final int MAX_PLAYERS_INDEX = 4;
    private static final int PLAY_TIME_INDEX = 5;
    private static final int MIN_AGE_INDEX = 6;
    private static final int USERS_RATED_INDEX = 7;
    private static final int RATING_AVERAGE_INDEX = 8;
    private static final int BGG_RANK_INDEX = 9;
    private static final int COMPLEXITY_AVERAGE_INDEX = 10;
    private static final int OWNED_USERS_INDEX = 11;
    private static final int MECHANICS_INDEX = 12;
    private static final int DOMAINS_INDEX = 13;

    private static final double MAX_RATING = 10.0;
    private static final double MAX_COMPLEXITY = 5.0;

    public static BoardGame of(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Line cannot be null or blank");
        }

        String[] fields = line.split(";", -1);

        if (fields.length != FIELDS_COUNT) {
            throw new IllegalArgumentException("Fields must be exactly 14");
        }

        fields = Arrays.stream(fields)
            .map(String::trim)
            .toArray(String[]::new);

        return parseFields(fields);
    }

    private static BoardGame parseFields(String[] fields) {
        int id = Integer.parseInt(fields[ID_INDEX]);
        String name = fields[NAME_INDEX];
        int yearPublished = Integer.parseInt(fields[YEAR_PUBLISHED_INDEX]);
        int minPlayers = Integer.parseInt(fields[MIN_PLAYERS_INDEX]);
        int maxPlayers = Integer.parseInt(fields[MAX_PLAYERS_INDEX]);
        int playTime = Integer.parseInt(fields[PLAY_TIME_INDEX]);
        int minAge = Integer.parseInt(fields[MIN_AGE_INDEX]);
        int usersRated = Integer.parseInt(fields[USERS_RATED_INDEX]);

        double ratingAverage = Double.parseDouble(
            fields[RATING_AVERAGE_INDEX].replace(',', '.'));

        int bggRank = Integer.parseInt(fields[BGG_RANK_INDEX]);

        double complexityAverage = Double.parseDouble(
            fields[COMPLEXITY_AVERAGE_INDEX].replace(',', '.'));

        int ownedUsers = Integer.parseInt(fields[OWNED_USERS_INDEX]);

        Set<String> mechanics = parseSet(fields[MECHANICS_INDEX]);
        Set<String> domains = parseSet(fields[DOMAINS_INDEX]);

        validate(id, name, minPlayers, maxPlayers, playTime, minAge, usersRated, ratingAverage,
            bggRank, complexityAverage, ownedUsers);

        return new BoardGame(id, name, yearPublished, minPlayers, maxPlayers, playTime, minAge, usersRated,
            ratingAverage, bggRank, complexityAverage, ownedUsers, mechanics, domains);
    }

    private static Set<String> parseSet(String value) {
        if (value.isBlank()) {
            return Set.of();
        }

        return Arrays.stream(value.split(","))
            .map(String::trim)
            .filter(e -> !e.isEmpty())
            .collect(Collectors.toUnmodifiableSet());
    }

    private static void validate(int id, String name, int minPlayers, int maxPlayers,
                                 int playTime, int minAge, int usersRated, double ratingAverage,
                                 int bggRank, double complexityAverage, int ownedUsers) {
        if (id <= 0 || bggRank <= 0 || name == null || name.isBlank() || minPlayers < 0 || maxPlayers < 0
            || playTime < 0 || minAge < 0 || usersRated < 0 || ownedUsers < 0) {
            throw new IllegalArgumentException("Invalid data");
        }

        if (minPlayers > maxPlayers) {
            throw new IllegalArgumentException("Min players cannot be more than max players");
        }

        if (!Double.isFinite(ratingAverage) || ratingAverage < 0 || ratingAverage > MAX_RATING) {
            throw new IllegalArgumentException("Rating average must be in [0, 10]");
        }

        if (!Double.isFinite(complexityAverage) || complexityAverage < 0 || complexityAverage > MAX_COMPLEXITY) {
            throw new IllegalArgumentException("Complexity average must be in [0, 5]");
        }
    }
}