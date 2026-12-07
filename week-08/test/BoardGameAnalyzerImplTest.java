import bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameAnalyzerImpl;
import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BoardGameAnalyzerImplTest {

    private static BoardGame createGame(
        int id,
        String name,
        int year,
        int usersRated,
        double rating,
        int rank,
        int ownedUsers,
        Set<String> mechanics,
        Set<String> domains
    ) {
        return new BoardGame(
            id, name, year, 2, 4, 60, 8,
            usersRated, rating, rank, 2.5, ownedUsers,
            mechanics, domains
        );
    }

    private static final BoardGame GAME_1 = createGame(
        1, "Game 1", 2020, 100, 8.0, 10, 500,
        Set.of("A", "B"), Set.of("Strategy")
    );

    private static final BoardGame GAME_2 = createGame(
        2, "Game 2", 2020, 200, 9.0, 5, 1000,
        Set.of("A", "C"), Set.of("Strategy", "Family")
    );

    private static final BoardGame GAME_3 = createGame(
        3, "Game 3", 2021, 200, 9.0, 8, 1000,
        Set.of("A", "B"), Set.of("Family")
    );

    private static final BoardGame GAME_4 = createGame(
        4, "Game 4", 2020, 200, 9.0, 7, 300,
        Set.of("B", "C"), Set.of("Abstract")
    );

    private static final List<BoardGame> GAMES =
        List.of(GAME_1, GAME_2, GAME_3, GAME_4);

    @Test
    void testBoardGameAnalyzerWithNullGamesThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new BoardGameAnalyzerImpl(null));
    }

    @Test
    void testBoardGameAnalyzerWithValidGames() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertEquals(GAMES, analyzer.allGames());
    }

    @Test
    void testAllGamesReturnsAllGames() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertEquals(GAMES, analyzer.allGames());
    }

    @Test
    void testAllGamesReturnsUnmodifiableList() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertThrows(UnsupportedOperationException.class,
            () -> analyzer.allGames().add(GAME_1));
    }

    @Test
    void testAllMechanicsReturnsUniqueMechanics() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        Set<String> expected = Set.of("A", "B", "C");

        assertEquals(expected, analyzer.allMechanics());
    }

    @Test
    void testAllMechanicsWithNoGamesReturnsEmptySet() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(List.of());

        assertTrue(analyzer.allMechanics().isEmpty());
    }
    
    @Test
    void testFindSuitableGamesReturnsEmptyListWhenNoGamesMatch() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        List<BoardGame> result =
            analyzer.findSuitableGames(10, 30, 5);

        assertTrue(result.isEmpty());
    }

    @Test
    void testFindSuitableGamesWithInvalidArgumentsThrowsException() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findSuitableGames(0, 60, 10));

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findSuitableGames(2, 0, 10));

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findSuitableGames(2, 60, -1));
    }

    @Test
    void testTopNMostOwnedGamesReturnsGamesSortedByOwnedUsers() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        List<BoardGame> result = analyzer.topNMostOwnedGames(2);

        assertEquals(2, result.size());
        assertEquals(GAME_2, result.get(0));
        assertEquals(GAME_3, result.get(1));
    }

    @Test
    void testTopNMostOwnedGamesWithZeroReturnsEmptyList() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertTrue(analyzer.topNMostOwnedGames(0).isEmpty());
    }

    @Test
    void testTopNMostOwnedGamesWithNegativeNThrowsException() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.topNMostOwnedGames(-1));
    }

    @Test
    void testAverageRatingByDomainCalculatesCorrectAverages() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        Map<String, Double> result = analyzer.averageRatingByDomain();

        assertEquals(8.5, result.get("Strategy"), 0.001);
        assertEquals(9.0, result.get("Family"), 0.001);
        assertEquals(9.0, result.get("Abstract"), 0.001);
    }

    @Test
    void testAverageRatingByDomainReturnsEmptyMapWhenThereAreNoGames() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(List.of());

        assertTrue(analyzer.averageRatingByDomain().isEmpty());
    }

    @Test
    void testHighestRatedGameByYearReturnsEmptyMapWhenThereAreNoGames() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(List.of());

        assertTrue(analyzer.highestRatedGameByYear().isEmpty());
    }

    @Test
    void testMechanicFrequencyByDomainReturnsEmptyMapWhenThereAreNoGames() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(List.of());

        assertTrue(analyzer.mechanicFrequencyByDomain().isEmpty());
    }

    @Test
    void testMechanicFrequencyByDomainKeepsDomainWithNoMechanics() {
        BoardGame game = createGame(
            5, "Game 5", 2022, 100, 7.0, 20, 200,
            Set.of(), Set.of("Abstract")
        );

        BoardGameAnalyzerImpl analyzer =
            new BoardGameAnalyzerImpl(List.of(game));

        Map<String, Map<String, Long>> result =
            analyzer.mechanicFrequencyByDomain();

        assertTrue(result.containsKey("Abstract"));
        assertTrue(result.get("Abstract").isEmpty());
    }

    @Test
    void testFindGamesFiltersAndSortsGames() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        List<BoardGame> result = analyzer.findGames(
            game -> game.ratingAverage() >= 9.0,
            Comparator.comparingInt(BoardGame::bggRank)
        );

        assertEquals(3, result.size());
        assertEquals(GAME_2, result.get(0));
        assertEquals(GAME_4, result.get(1));
        assertEquals(GAME_3, result.get(2));
    }

    @Test
    void testFindGamesWithNullFilterThrowsException() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findGames(null, Comparator.comparingInt(BoardGame::id)));
    }

    @Test
    void testFindGamesWithNullComparatorThrowsException() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findGames(game -> true, null));
    }

    @Test
    void testFindGamesReturnsEmptyListWhenNoGamesMatch() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertTrue(analyzer.findGames(
            game -> game.ratingAverage() > 10,
            Comparator.comparingInt(BoardGame::id)
        ).isEmpty());
    }

    @Test
    void testRecommendSimilarGamesReturnsGamesSortedBySimilarity() {
        BoardGame reference = createGame(
            10, "Reference", 2020, 100, 8.0, 10, 500,
            Set.of("A", "B"), Set.of("Strategy")
        );

        BoardGame similar = createGame(
            11, "Similar", 2020, 100, 8.0, 5, 500,
            Set.of("A", "B"), Set.of("Strategy")
        );

        BoardGame partlySimilar = createGame(
            12, "Partly Similar", 2020, 100, 8.0, 8, 500,
            Set.of("A"), Set.of("Strategy")
        );

        BoardGame unrelated = createGame(
            13, "Unrelated", 2020, 100, 8.0, 3, 500,
            Set.of("C", "D"), Set.of("Strategy")
        );

        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(
            List.of(reference, partlySimilar, unrelated, similar)
        );

        List<BoardGame> result =
            analyzer.recommendSimilarGames(10, 2);

        assertEquals(2, result.size());
        assertEquals(similar, result.get(0));
        assertEquals(partlySimilar, result.get(1));
    }

    @Test
    void testRecommendSimilarGamesWithZeroNReturnsEmptyList() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertTrue(analyzer.recommendSimilarGames(1, 0).isEmpty());
    }

    @Test
    void testRecommendSimilarGamesWithNegativeNThrowsException() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.recommendSimilarGames(1, -1));
    }

    @Test
    void testRecommendSimilarGamesWithNonexistentIdThrowsException() {
        BoardGameAnalyzerImpl analyzer = new BoardGameAnalyzerImpl(GAMES);

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.recommendSimilarGames(999, 2));
    }

    @Test
    void testRecommendSimilarGamesDoesNotReturnGamesWithZeroSimilarity() {
        BoardGame first = createGame(
            20, "First", 2020, 100, 8.0, 10, 500,
            Set.of(), Set.of("Strategy")
        );

        BoardGame second = createGame(
            21, "Second", 2020, 100, 8.0, 5, 500,
            Set.of(), Set.of("Strategy")
        );

        BoardGameAnalyzerImpl analyzer =
            new BoardGameAnalyzerImpl(List.of(first, second));

        assertTrue(analyzer.recommendSimilarGames(20, 5).isEmpty());
    }
}
