package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.List;
import java.util.Map;

public record BatchAssignment(Map<String, String> promptToModel, List<String> unassignedPromptIds,
                              double totalScore) {
    public BatchAssignment {
        if (promptToModel == null) {
            throw new IllegalArgumentException("Prompt to model cannot be null");
        }

        for (var entry : promptToModel.entrySet()) {
            if (entry.getKey() == null || entry.getKey().isBlank()
                || entry.getValue() == null || entry.getValue().isBlank()) {
                throw new IllegalArgumentException("Prompt to model cannot contain null or blank");
            }
        }

        if (unassignedPromptIds == null) {
            throw new IllegalArgumentException("Unassigned prompt ids cannot be null");
        }

        for (String id : unassignedPromptIds) {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("Unassigned prompt ids cannot contain null or blank");
            }
        }

        if (!Double.isFinite(totalScore) || totalScore < 0) {
            throw new IllegalArgumentException("Total score cannot be negative");
        }

        promptToModel = Map.copyOf(promptToModel);
        unassignedPromptIds = List.copyOf(unassignedPromptIds);
    }
}
