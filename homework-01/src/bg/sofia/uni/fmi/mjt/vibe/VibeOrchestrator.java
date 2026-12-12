package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VibeOrchestrator implements VibeOrchestratorAPI {
    private record ScoredModel(Model model, double score) implements Comparable<ScoredModel> {
        @Override
        public int compareTo(ScoredModel other) {
            int byScore = Double.compare(other.score, this.score);
            if (byScore != 0) {
                return byScore;
            }

            return this.model.id().compareTo(other.model.id());
        }
    }

    private record ScoredPair(Prompt prompt, Model model, double score) implements Comparable<ScoredPair> {
        @Override
        public int compareTo(ScoredPair other) {
            int byScore = Double.compare(other.score, this.score);
            if (byScore != 0) {
                return byScore;
            }

            int byPrompt = this.prompt.id().compareTo(other.prompt.id());
            if (byPrompt != 0) {
                return byPrompt;
            }

            return this.model.id().compareTo(other.model.id());
        }
    }

    private final Map<String, Model> models;

    public VibeOrchestrator() {
        models = new HashMap<>();
    }

    @Override
    public Model registerModel(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (models.containsKey(model.id())) {
            throw new ModelAlreadyExistsException("Model already exists");
        }

        models.put(model.id(), model);
        return model;
    }

    @Override
    public Model deregisterModel(String modelId) {
        if (modelId == null || modelId.isBlank()) {
            throw new IllegalArgumentException("Model id cannot be null or blank");
        }

        if (!models.containsKey(modelId)) {
            throw new ModelNotFoundException("Model not found");
        }

        Model model = models.get(modelId);
        models.remove(modelId);
        return model;
    }

    @Override
    public RoutingResult route(Prompt prompt, ScoringStrategy strategy) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        List<ScoredModel> scoredModels = new ArrayList<>();
        for (Model m : models.values()) {
            if (isEligible(m, prompt)) {
                scoredModels.add(new ScoredModel(m, strategy.score(m, prompt)));
            }
        }

        if (scoredModels.isEmpty()) {
            throw new NoEligibleModelException("No eligible model");
        }

        Collections.sort(scoredModels);

        ScoredModel chosenModel = scoredModels.getFirst();
        List<Model> alternatives = new ArrayList<>();
        for (int i = 1; i < scoredModels.size(); i++) {
            alternatives.add(scoredModels.get(i).model);
        }

        return new RoutingResult(prompt, chosenModel.model, chosenModel.score, alternatives);
    }

    @Override
    public List<Model> findEligibleModels(Prompt prompt) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        List<Model> eligibleModels = new ArrayList<>();
        for (Model m : models.values()) {
            if (isEligible(m, prompt)) {
                eligibleModels.add(m);
            }
        }

        eligibleModels.sort(new Comparator<Model>() {
            @Override
            public int compare(Model o1, Model o2) {
                return o1.id().compareTo(o2.id());
            }
        });

        return Collections.unmodifiableList(eligibleModels);
    }

    @Override
    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy) {
        validatePrompts(prompts);

        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        List<ScoredPair> modelPrompts = buildScoredPairs(prompts, strategy);

        Collections.sort(modelPrompts);

        Map<String, Integer> remaining = createCapacityMap();

        List<ScoredPair> accepted = assignPairs(modelPrompts, remaining);

        Map<String, String> promptToModel = new HashMap<>();
        double totalScore = 0;
        for (ScoredPair pair : accepted) {
            promptToModel.put(pair.prompt.id(), pair.model.id());
            totalScore += pair.score();
        }

        List<String> unassignedPromptIds = findUnassignedPrompts(prompts, promptToModel);

        return new BatchAssignment(promptToModel, unassignedPromptIds, totalScore);
    }

    @Override
    public BatchAssignment routeBatchOptimal(List<Prompt> prompts, ScoringStrategy strategy) {
        throw new UnsupportedOperationException("Unsupported operation");
    }

    @Override
    public List<CapabilityGap> analyzeCapabilityGaps(List<Prompt> prompts, int limit) {
        validatePrompts(prompts);

        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }

        Set<Capability> fleetCapabilities = new HashSet<>();
        for (Model m : models.values()) {
            fleetCapabilities.addAll(m.capabilities());
        }

        int[] unlocked = new int[Capability.values().length];
        for (Prompt p : prompts) {
            Capability missingCapability = findMissingCapability(p, fleetCapabilities);
            if (missingCapability != null && canServeWithout(p, missingCapability)) {
                unlocked[missingCapability.ordinal()]++;
            }
        }

        List<CapabilityGap> result = getCapabilityGaps(limit, unlocked);
        return Collections.unmodifiableList(result);
    }

    @Override
    public FleetStatistics getFleetStatistics(List<Prompt> observedPrompts) {
        validatePrompts(observedPrompts);

        return new FleetStatistics(models.size(), findMostCommonCapability(),
            findMostDemandedCapability(observedPrompts), findCheapestModelId(),
            findAverageContextWindow());
    }

    private boolean isEligible(Model m, Prompt p) {
        return m.capabilities().containsAll(p.requiredCapabilities())
            && m.contextWindowTokens() >= p.estimatedTokens()
            && m.costPerKToken().compareTo(p.maxCostPerKToken()) <= 0
            && m.latencyMillis() <= p.maxLatencyMillis();
    }

    private List<ScoredPair> buildScoredPairs(List<Prompt> prompts, ScoringStrategy strategy) {
        List<ScoredPair> modelPrompts = new ArrayList<>();
        for (Prompt p : prompts) {
            for (Model m : models.values()) {
                if (isEligible(m, p)) {
                    modelPrompts.add(new ScoredPair(p, m, strategy.score(m, p)));
                }
            }
        }

        return modelPrompts;
    }

    private Map<String, Integer> createCapacityMap() {
        Map<String, Integer> remaining = new HashMap<>();
        for (Model m : models.values()) {
            remaining.put(m.id(), m.capacity());
        }

        return remaining;
    }

    private List<ScoredPair> assignPairs(List<ScoredPair> modelPrompts, Map<String, Integer> remaining) {
        List<ScoredPair> accepted = new ArrayList<>();
        Map<String, String> assigned = new HashMap<>();

        for (ScoredPair pair : modelPrompts) {
            boolean isPromptFree = !assigned.containsKey(pair.prompt.id());
            boolean isModelFree = remaining.get(pair.model.id()) > 0;

            if (isPromptFree && isModelFree) {
                assigned.put(pair.prompt.id(), pair.model.id());
                remaining.put(pair.model.id(), remaining.get(pair.model.id()) - 1);
                accepted.add(pair);
            }
        }

        return accepted;
    }

    private List<String> findUnassignedPrompts(List<Prompt> prompts, Map<String, String> promptToModel) {
        List<String> unassignedPromptIds = new ArrayList<>();
        for (Prompt p : prompts) {
            if (!promptToModel.containsKey(p.id())) {
                unassignedPromptIds.add(p.id());
            }
        }

        return unassignedPromptIds;
    }

    private void validatePrompts(List<Prompt> prompts) {
        if (prompts == null) {
            throw new IllegalArgumentException("Prompts cannot be null");
        }

        for (Prompt p : prompts) {
            if (p == null) {
                throw new IllegalArgumentException("Prompts cannot contain null");
            }
        }
    }

    private Capability findMissingCapability(Prompt p, Set<Capability> fleetCapabilities) {
        int count = 0;
        Capability missingCapability = null;

        for (Capability c : p.requiredCapabilities()) {
            if (!fleetCapabilities.contains(c)) {
                missingCapability = c;
                count++;
            }
        }

        return count == 1 ? missingCapability : null;
    }

    private boolean meetsLimits(Model m, Prompt p) {
        return m.contextWindowTokens() >= p.estimatedTokens()
            && m.costPerKToken().compareTo(p.maxCostPerKToken()) <= 0
            && m.latencyMillis() <= p.maxLatencyMillis();
    }

    private boolean canServeWithout(Prompt p, Capability ignored) {
        Set<Capability> required = new HashSet<>(p.requiredCapabilities());
        required.remove(ignored);

        for (Model m : models.values()) {
            if (m.capabilities().containsAll(required) && meetsLimits(m, p)) {
                return true;
            }
        }
        return false;
    }

    private List<CapabilityGap> getCapabilityGaps(int limit, int[] unlocked) {
        List<CapabilityGap> gaps = new ArrayList<>();
        for (Capability c : Capability.values()) {
            if (unlocked[c.ordinal()] > 0) {
                gaps.add(new CapabilityGap(c, unlocked[c.ordinal()]));
            }
        }

        gaps.sort(new Comparator<CapabilityGap>() {
            @Override
            public int compare(CapabilityGap o1, CapabilityGap o2) {
                return Integer.compare(o2.unlockedPromptCount(), o1.unlockedPromptCount());
            }
        });

        return new ArrayList<>(gaps.subList(0, Math.min(limit, gaps.size())));
    }

    private Capability findMostCommonCapability() {
        int[] counts = new int[Capability.values().length];
        for (Model m : models.values()) {
            for (Capability c : m.capabilities()) {
                counts[c.ordinal()]++;
            }
        }

        return findMostFrequent(counts);
    }

    private Capability findMostDemandedCapability(List<Prompt> observedPrompts) {
        int[] counts = new int[Capability.values().length];
        for (Prompt p : observedPrompts) {
            for (Capability c : p.requiredCapabilities()) {
                counts[c.ordinal()]++;
            }
        }

        return findMostFrequent(counts);
    }

    private Capability findMostFrequent(int[] counts) {
        Capability best = null;
        int max = 0;
        for (Capability c : Capability.values()) {
            if (counts[c.ordinal()] > max) {
                best = c;
                max = counts[c.ordinal()];
            }
        }

        return best;
    }

    private String findCheapestModelId() {
        Model cheapest = null;
        for (Model m : models.values()) {
            if (cheapest == null) {
                cheapest = m;
                continue;
            }

            int byCost = m.costPerKToken().compareTo(cheapest.costPerKToken());
            if (byCost < 0 || (byCost == 0 && m.id().compareTo(cheapest.id()) < 0)) {
                cheapest = m;
            }
        }

        return cheapest == null ? null : cheapest.id();
    }

    private double findAverageContextWindow() {
        double sum = 0;
        for (Model m : models.values()) {
            sum += m.contextWindowTokens();
        }

        return models.isEmpty() ? 0.0 : sum / models.size();
    }
}
