package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.scoring.FastestScoringStrategy;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FastestScoringStrategyTest {
    @Test
    void testScoreWithNullModelThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new FastestScoringStrategy().score(null, ScoringStrategyTestData.createP1()));
    }

    @Test
    void testScoreWithNullPromptThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new FastestScoringStrategy().score(ScoringStrategyTestData.createAtlas(), null));
    }

    @Test
    void testScoreForAtlas() {
        Assertions.assertEquals(0.4000, new FastestScoringStrategy().score(ScoringStrategyTestData.createAtlas(),
            ScoringStrategyTestData.createP1()), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testScoreForBolt() {
        Assertions.assertEquals(0.8333, new FastestScoringStrategy().score(ScoringStrategyTestData.createBolt(),
            ScoringStrategyTestData.createP1()), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testScoreForPebble() {
        Assertions.assertEquals(0.2857, new FastestScoringStrategy().score(ScoringStrategyTestData.createPebble(),
            ScoringStrategyTestData.createP1()), ScoringStrategyTestData.DELTA);
    }
}
