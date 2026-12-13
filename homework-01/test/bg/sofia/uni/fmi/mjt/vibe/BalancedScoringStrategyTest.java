package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.scoring.BalancedScoringStrategy;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BalancedScoringStrategyTest {
    @Test
    void testScoreWithNullModelThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new BalancedScoringStrategy().score(null, ScoringStrategyTestData.createP1()));
    }

    @Test
    void testScoreWithNullPromptThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new BalancedScoringStrategy().score(ScoringStrategyTestData.createAtlas(), null));
    }

    @Test
    void testScoreForAtlas() {
        Assertions.assertEquals(0.6850, new BalancedScoringStrategy().score(ScoringStrategyTestData.createAtlas(),
            ScoringStrategyTestData.createP1()), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testScoreForBolt() {
        Assertions.assertEquals(0.6367, new BalancedScoringStrategy().score(ScoringStrategyTestData.createBolt(),
            ScoringStrategyTestData.createP1()), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testScoreForPebble() {
        Assertions.assertEquals(0.5721, new BalancedScoringStrategy().score(ScoringStrategyTestData.createPebble(),
            ScoringStrategyTestData.createP1()), ScoringStrategyTestData.DELTA);
    }
}
