package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.List;

public record RoutingResult(Prompt prompt, Model chosenModel, double score, List<Model> alternatives) {
    public RoutingResult {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        if (chosenModel == null) {
            throw new IllegalArgumentException("Chosen model cannot be null");
        }

        if (!Double.isFinite(score) || score < 0) {
            throw new IllegalArgumentException("Score cannot be negative");
        }

        if (alternatives == null) {
            throw new IllegalArgumentException("Alternatives cannot be null");
        }

        for (Model alternative : alternatives) {
            if (alternative == null) {
                throw new IllegalArgumentException("Alternatives cannot contain null");
            }
        }

        alternatives = List.copyOf(alternatives);
    }
}
