package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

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
        return games.stream()
            .flatMap(g -> g.mechanics().stream())
            .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public List<BoardGame> findSuitableGames(int playerCount, int maxPlayTime, int youngestPlayerAge) {
        if (playerCount <= 0 || maxPlayTime <= 0 || youngestPlayerAge < 0) {
            throw new IllegalArgumentException("Invalid data");
        }

        return games.stream()
            .filter(g -> g.minPlayers() <= playerCount && g.maxPlayers() >= playerCount)
            .filter(g -> g.playTime() <= maxPlayTime)
            .filter(g -> g.minAge() <= youngestPlayerAge)
            .sorted(Comparator.comparingInt(BoardGame::bggRank).thenComparingInt(BoardGame::id))
            .toList();
    }

    @Override
    public List<BoardGame> topNMostOwnedGames(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N cannot be negative");
        }

        return games.stream()
            .sorted(Comparator.comparingInt(BoardGame::ownedUsers).reversed()
                .thenComparingInt(BoardGame::bggRank)
                .thenComparingInt(BoardGame::id))
            .limit(n)
            .toList();
    }

    @Override
    public Map<String, Double> averageRatingByDomain() {
        return games.stream()
            .flatMap(g -> g.domains().stream()
                .map(d -> Map.entry(d, g.ratingAverage())))
            .collect(Collectors.groupingBy(
                Map.Entry::getKey,
                Collectors.averagingDouble(Map.Entry::getValue)
            ));
    }

    @Override
    public Map<Integer, BoardGame> highestRatedGameByYear() {
        return games.stream()
            .collect(Collectors.toMap(
                BoardGame::yearPublished,
                g -> g,
                (game1, game2) -> Comparator
                    .comparingDouble(BoardGame::ratingAverage)
                    .thenComparingInt(BoardGame::usersRated)
                    .thenComparing(
                        Comparator.comparingInt(BoardGame::id).reversed()
                    )
                    .max(game1, game2)
            ));
    }

    @Override
    public Map<String, Map<String, Long>> mechanicFrequencyByDomain() {
        return games.stream()
            .flatMap(g -> g.domains().stream()
                .map(d -> Map.entry(d, g)))
            .collect(Collectors.groupingBy(
                Map.Entry::getKey,
                Collectors.flatMapping(
                    e -> e.getValue().mechanics().stream(),
                    Collectors.groupingBy(
                        m -> m,
                        Collectors.counting()
                    )
                )
            ));
    }

    @Override
    public List<BoardGame> findGames(Predicate<BoardGame> filter, Comparator<BoardGame> comparator) {
        if (filter == null || comparator == null) {
            throw new IllegalArgumentException("Invalid data");
        }

        return games.stream()
            .filter(filter)
            .sorted(comparator)
            .toList();
    }

    @Override
    public List<BoardGame> recommendSimilarGames(int gameId, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N cannot be negative");
        }

        var game = games.stream()
            .filter(g -> g.id() == gameId)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Game does not exist"));

        return games.stream()
            .filter(g->g.id() != gameId)
            .filter(g-> calculateSimilarity(game, g) > 0)
            .map(g->Map.entry(g, calculateSimilarity(game, g)))
            .sorted(Map.Entry.<BoardGame, Double>comparingByValue().reversed()
                .thenComparingInt(e-> e.getKey().bggRank())
                .thenComparingInt(e->e.getKey().id()))
            .map(Map.Entry::getKey)
            .limit(n)
            .toList();
    }

    private double calculateSimilarity(BoardGame game1, BoardGame game2) {
        var mechanics1 = game1.mechanics();
        var mechanics2 = game2.mechanics();

        Set<String> intersection = new HashSet<>(mechanics1);
        intersection.retainAll(mechanics2);

        Set<String> union = new HashSet<>(mechanics1);
        union.addAll(mechanics2);

        if (union.isEmpty()) {
            return 0.0;
        }

        return (double) intersection.size() / union.size();
    }
}
