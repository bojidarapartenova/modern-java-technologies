package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.scoring.CheapestScoringStrategy;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CheapestScoringStrategyTest {
    @Test
    void testScoreWithNullModelThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new CheapestScoringStrategy().score(null, ScoringStrategyTestData.createP1()));
    }

    @Test
    void testScoreWithNullPromptThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new CheapestScoringStrategy().score(ScoringStrategyTestData.createAtlas(), null));
    }

    @Test
    void testScoreForAtlas() {
        Assertions.assertEquals(0.4000, new CheapestScoringStrategy().score(ScoringStrategyTestData.createAtlas(),
            ScoringStrategyTestData.createP1()), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testScoreForBolt() {
        Assertions.assertEquals(0.2000, new CheapestScoringStrategy().score(ScoringStrategyTestData.createBolt(),
            ScoringStrategyTestData.createP1()), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testScoreForPebble() {
        Assertions.assertEquals(0.6667, new CheapestScoringStrategy().score(ScoringStrategyTestData.createPebble(),
            ScoringStrategyTestData.createP1()), ScoringStrategyTestData.DELTA);
    }
}
