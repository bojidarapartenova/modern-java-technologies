package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class BalancedScoringStrategy implements ScoringStrategy {
    private static final double COST_WEIGHT = 0.3;
    private static final double SPEED_WEIGHT = 0.2;
    private static final double QUALITY_WEIGHT = 0.3;
    private static final double HEADROOM_WEIGHT = 0.2;

    private final ScoringStrategy costStrategy = new CheapestScoringStrategy();
    private final ScoringStrategy speedStrategy = new FastestScoringStrategy();

    public BalancedScoringStrategy() {

    }

    @Override
    public double score(Model model, Prompt prompt) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        double costScore = costStrategy.score(model, prompt);
        double speedScore = speedStrategy.score(model, prompt);
        double qualityScore = model.qualityScore();
        double headroomScore = Math.min(1.0, model.contextWindowTokens() / (2.0 * prompt.estimatedTokens()));

        return COST_WEIGHT * costScore
            + SPEED_WEIGHT * speedScore
            + QUALITY_WEIGHT * qualityScore
            + HEADROOM_WEIGHT * headroomScore;
    }
}
