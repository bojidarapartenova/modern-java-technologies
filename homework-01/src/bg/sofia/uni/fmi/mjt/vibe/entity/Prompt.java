package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Prompt(String id, Set<Capability> requiredCapabilities, int estimatedTokens, BigDecimal maxCostPerKToken,
                     int maxLatencyMillis) {
    public Prompt {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id cannot be null or blank");
        }

        if (requiredCapabilities == null || requiredCapabilities.isEmpty()) {
            throw new IllegalArgumentException("Required capabilities cannot be empty");
        }

        for (Capability requiredCapability : requiredCapabilities) {
            if (requiredCapability == null) {
                throw new IllegalArgumentException("Required capabilities cannot contain null");
            }
        }

        if (estimatedTokens <= 0) {
            throw new IllegalArgumentException("Estimated tokens must be positive");
        }

        if (maxCostPerKToken == null || maxCostPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Max cost per token cannot be negative");
        }

        if (maxLatencyMillis < 0) {
            throw new IllegalArgumentException("Max latency millis cannot be negative");
        }

        requiredCapabilities = Set.copyOf(requiredCapabilities);
    }
}
