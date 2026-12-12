package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Model(String id, Set<Capability> capabilities, BigDecimal costPerKToken, int latencyMillis,
                    int contextWindowTokens, double qualityScore, int capacity) {
    public Model {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id cannot be null or blank");
        }

        if (capabilities == null || capabilities.isEmpty()) {
            throw new IllegalArgumentException("Capabilities cannot be empty");
        }

        for (Capability capability : capabilities) {
            if (capability == null) {
                throw new IllegalArgumentException("Capabilities cannot contain null");
            }
        }

        if (costPerKToken == null || costPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cost per token cannot be negative");
        }

        if (latencyMillis < 0) {
            throw new IllegalArgumentException("Latency millis cannot be negative");
        }

        if (contextWindowTokens <= 0) {
            throw new IllegalArgumentException("Context window tokens must be positive");
        }

        if (!Double.isFinite(qualityScore) || qualityScore < 0 || qualityScore > 1) {
            throw new IllegalArgumentException("Quality score must be in [0, 1]");
        }

        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }

        capabilities = Set.copyOf(capabilities);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Model other)) {
            return false;
        }

        return this.id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
