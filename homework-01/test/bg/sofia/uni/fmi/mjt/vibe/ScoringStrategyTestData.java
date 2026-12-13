package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import java.math.BigDecimal;
import java.util.Set;

public final class ScoringStrategyTestData {
    public static final double DELTA = 0.0001;

    private ScoringStrategyTestData() {
    }

    public static Model createAtlas() {
        return new Model("atlas", Set.of(Capability.CODING, Capability.REASONING, Capability.STRUCTURED_OUTPUT),
            new BigDecimal("1.50"), 1500, 200000, 0.95, 1);
    }

    public static Model createBolt() {
        return new Model("bolt", Set.of(Capability.CODING, Capability.FUNCTION_CALLING),
            new BigDecimal("4.00"), 200, 100000, 0.70, 2);
    }

    public static Model createPebble() {
        return new Model("pebble", Set.of(Capability.CODING, Capability.MULTILINGUAL),
            new BigDecimal("0.50"), 2500, 60000, 0.55, 3);
    }

    public static Model createSpark() {
        return new Model("spark", Set.of(Capability.CODING, Capability.FUNCTION_CALLING),
            new BigDecimal("0.10"), 100, 32000, 0.60, 4);
    }

    public static Prompt createP1() {
        return new Prompt("p1", Set.of(Capability.CODING), 40000, new BigDecimal("5.00"),
            3000);
    }
}
