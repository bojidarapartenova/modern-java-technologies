package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.VibeOrchestrator;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.BalancedScoringStrategy;
import bg.sofia.uni.fmi.mjt.vibe.scoring.CheapestScoringStrategy;
import bg.sofia.uni.fmi.mjt.vibe.scoring.FastestScoringStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VibeOrchestratorTest {
    private VibeOrchestrator orchestrator;

    @BeforeEach
    void setUp() {
        orchestrator = new VibeOrchestrator();
        orchestrator.registerModel(ScoringStrategyTestData.createAtlas());
        orchestrator.registerModel(ScoringStrategyTestData.createBolt());
        orchestrator.registerModel(ScoringStrategyTestData.createPebble());
        orchestrator.registerModel(ScoringStrategyTestData.createSpark());
    }

    @Test
    void testRegisterModelWithNullModelThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.registerModel(null));
    }

    @Test
    void testRegisterModelReturnsTheSameInstance() {
        Model model = createModel("new-model", "1", 100, 50000);

        assertSame(model, orchestrator.registerModel(model));
    }

    @Test
    void testRegisterModelWithExistingIdThrowsException() {
        Model duplicate = createModel("atlas", "1", 100, 50000);

        assertThrows(ModelAlreadyExistsException.class, () -> orchestrator.registerModel(duplicate));
    }

    @Test
    void testDeregisterModelWithNullIdThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.deregisterModel(null));
    }

    @Test
    void testDeregisterModelWithBlankIdThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.deregisterModel(" "));
    }

    @Test
    void testDeregisterModelWithUnknownIdThrowsException() {
        assertThrows(ModelNotFoundException.class, () -> orchestrator.deregisterModel("unknown"));
    }

    @Test
    void testDeregisterModelReturnsRemovedModel() {
        Model removed = orchestrator.deregisterModel("atlas");

        assertEquals("atlas", removed.id());
    }

    @Test
    void testDeregisteredModelIsNoLongerEligible() {
        orchestrator.deregisterModel("atlas");

        List<Model> eligible = orchestrator.findEligibleModels(ScoringStrategyTestData.createP1());

        assertEquals(List.of("bolt", "pebble"), idsOf(eligible));
    }

    @Test
    void testDeregisteredModelCanBeRegisteredAgain() {
        orchestrator.deregisterModel("atlas");

        Model atlas = ScoringStrategyTestData.createAtlas();

        assertSame(atlas, orchestrator.registerModel(atlas));
    }

    @Test
    void testFindEligibleModelsWithNullPromptThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.findEligibleModels(null));
    }

    @Test
    void testFindEligibleModelsReturnsEligibleModelsSortedById() {
        List<Model> eligible = orchestrator.findEligibleModels(ScoringStrategyTestData.createP1());

        assertEquals(List.of("atlas", "bolt", "pebble"), idsOf(eligible));
    }

    @Test
    void testFindEligibleModelsExcludesModelWithMissingCapability() {
        Prompt prompt = createPrompt(Set.of(Capability.CODING, Capability.REASONING), 40000, "5.00",
            3000);

        assertEquals(List.of("atlas"), idsOf(orchestrator.findEligibleModels(prompt)));
    }

    @Test
    void testFindEligibleModelsExcludesModelWithTooSmallContextWindow() {
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 150000, "5.00", 3000);

        assertEquals(List.of("atlas"), idsOf(orchestrator.findEligibleModels(prompt)));
    }

    @Test
    void testFindEligibleModelsExcludesModelWithTooHighCost() {
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 10000, "1.00", 3000);

        assertEquals(List.of("pebble", "spark"), idsOf(orchestrator.findEligibleModels(prompt)));
    }

    @Test
    void testFindEligibleModelsExcludesModelWithTooHighLatency() {
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 10000, "5.00", 300);

        assertEquals(List.of("bolt", "spark"), idsOf(orchestrator.findEligibleModels(prompt)));
    }

    @Test
    void testFindEligibleModelsIncludesModelsExactlyOnTheLimits() {
        Model model = createModel("exact", "2.50", 700, 5000);
        VibeOrchestrator single = new VibeOrchestrator();
        single.registerModel(model);
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 5000, "2.50", 700);

        assertEquals(List.of("exact"), idsOf(single.findEligibleModels(prompt)));
    }

    @Test
    void testFindEligibleModelsComparesCostIgnoringScale() {
        Model model = createModel("scaled", "1.0", 100, 5000);
        VibeOrchestrator single = new VibeOrchestrator();
        single.registerModel(model);
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 1000, "1.00", 1000);

        assertEquals(List.of("scaled"), idsOf(single.findEligibleModels(prompt)));
    }

    @Test
    void testFindEligibleModelsWithNoEligibleModelsReturnsEmptyList() {
        Prompt prompt = createPrompt(Set.of(Capability.VISION), 1000, "5.00", 3000);

        assertTrue(orchestrator.findEligibleModels(prompt).isEmpty());
    }

    @Test
    void testFindEligibleModelsReturnsUnmodifiableList() {
        List<Model> eligible = orchestrator.findEligibleModels(ScoringStrategyTestData.createP1());
        Model extra = ScoringStrategyTestData.createSpark();

        assertThrows(UnsupportedOperationException.class, () -> eligible.add(extra));
    }

    @Test
    void testFindEligibleModelsSortsByIdCaseSensitively() {
        VibeOrchestrator single = new VibeOrchestrator();
        single.registerModel(createModel("a", "1", 100, 5000));
        single.registerModel(createModel("B", "1", 100, 5000));
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 1000, "5.00", 1000);

        assertEquals(List.of("B", "a"), idsOf(single.findEligibleModels(prompt)));
    }

    @Test
    void testRouteWithNullPromptThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.route(null, new CheapestScoringStrategy()));
    }

    @Test
    void testRouteWithNullStrategyThrowsException() {
        Prompt prompt = ScoringStrategyTestData.createP1();

        assertThrows(IllegalArgumentException.class, () -> orchestrator.route(prompt, null));
    }

    @Test
    void testRouteWithNoEligibleModelThrowsException() {
        Prompt prompt = createPrompt(Set.of(Capability.VISION), 1000, "5.00", 3000);
        CheapestScoringStrategy strategy = new CheapestScoringStrategy();

        assertThrows(NoEligibleModelException.class, () -> orchestrator.route(prompt, strategy));
    }

    @Test
    void testRouteWithCheapestStrategyChoosesPebble() {
        RoutingResult result = orchestrator.route(ScoringStrategyTestData.createP1(),
            new CheapestScoringStrategy());

        assertEquals("pebble", result.chosenModel().id());
        assertEquals(0.6667, result.score(), ScoringStrategyTestData.DELTA);
        assertEquals(List.of("atlas", "bolt"), idsOf(result.alternatives()));
    }

    @Test
    void testRouteWithFastestStrategyChoosesBolt() {
        RoutingResult result = orchestrator.route(ScoringStrategyTestData.createP1(),
            new FastestScoringStrategy());

        assertEquals("bolt", result.chosenModel().id());
        assertEquals(0.8333, result.score(), ScoringStrategyTestData.DELTA);
        assertEquals(List.of("atlas", "pebble"), idsOf(result.alternatives()));
    }

    @Test
    void testRouteWithBalancedStrategyChoosesAtlas() {
        RoutingResult result = orchestrator.route(ScoringStrategyTestData.createP1(),
            new BalancedScoringStrategy());

        assertEquals("atlas", result.chosenModel().id());
        assertEquals(0.6850, result.score(), ScoringStrategyTestData.DELTA);
        assertEquals(List.of("bolt", "pebble"), idsOf(result.alternatives()));
    }

    @Test
    void testRouteReturnsGivenPrompt() {
        Prompt prompt = ScoringStrategyTestData.createP1();

        RoutingResult result = orchestrator.route(prompt, new CheapestScoringStrategy());

        assertSame(prompt, result.prompt());
    }

    @Test
    void testRouteWithSingleEligibleModelHasNoAlternatives() {
        Prompt prompt = createPrompt(Set.of(Capability.CODING, Capability.REASONING), 40000, "5.00",
            3000);

        RoutingResult result = orchestrator.route(prompt, new CheapestScoringStrategy());

        assertEquals("atlas", result.chosenModel().id());
        assertTrue(result.alternatives().isEmpty());
    }

    @Test
    void testRouteWithEqualScoresPrefersSmallerId() {
        VibeOrchestrator tied = new VibeOrchestrator();
        tied.registerModel(createModel("zeta", "1", 100, 5000));
        tied.registerModel(createModel("alpha", "1", 100, 5000));
        tied.registerModel(createModel("mid", "1", 100, 5000));
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 1000, "5.00", 1000);

        RoutingResult result = tied.route(prompt, new CheapestScoringStrategy());

        assertEquals("alpha", result.chosenModel().id());
        assertEquals(List.of("mid", "zeta"), idsOf(result.alternatives()));
    }

    @Test
    void testRouteBatchWithNullPromptsThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.routeBatch(null, new CheapestScoringStrategy()));
    }

    @Test
    void testRouteBatchWithNullStrategyThrowsException() {
        List<Prompt> prompts = List.of(ScoringStrategyTestData.createP1());

        assertThrows(IllegalArgumentException.class, () -> orchestrator.routeBatch(prompts, null));
    }

    @Test
    void testRouteBatchWithPromptsContainingNullThrowsException() {
        List<Prompt> prompts = new ArrayList<>();
        prompts.add(ScoringStrategyTestData.createP1());
        prompts.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.routeBatch(prompts, new CheapestScoringStrategy()));
    }

    @Test
    void testRouteBatchWithEmptyBatchReturnsEmptyAssignment() {
        BatchAssignment result = orchestrator.routeBatch(List.of(), new CheapestScoringStrategy());

        assertTrue(result.promptToModel().isEmpty());
        assertTrue(result.unassignedPromptIds().isEmpty());
        assertEquals(0.0, result.totalScore(), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testRouteBatchWithNoRegisteredModelsLeavesAllPromptsUnassigned() {
        VibeOrchestrator empty = new VibeOrchestrator();
        List<Prompt> prompts = List.of(createBatchPrompt("p1", Set.of(Capability.CODING)),
            createBatchPrompt("p2", Set.of(Capability.CODING)));

        BatchAssignment result = empty.routeBatch(prompts, new CheapestScoringStrategy());

        assertTrue(result.promptToModel().isEmpty());
        assertEquals(List.of("p1", "p2"), result.unassignedPromptIds());
    }

    @Test
    void testRouteBatchWithoutEligibleModelLeavesPromptUnassigned() {
        List<Prompt> prompts = List.of(createBatchPrompt("p1", Set.of(Capability.VISION)),
            createBatchPrompt("p2", Set.of(Capability.CODING)));

        BatchAssignment result = orchestrator.routeBatch(prompts, new CheapestScoringStrategy());

        assertEquals(Map.of("p2", "pebble"), result.promptToModel());
        assertEquals(List.of("p1"), result.unassignedPromptIds());
    }

    @Test
    void testRouteBatchRespectsModelCapacityAndFallsBackToNextBestModel() {
        List<Prompt> prompts = List.of(createBatchPrompt("p1", Set.of(Capability.CODING)),
            createBatchPrompt("p2", Set.of(Capability.CODING)),
            createBatchPrompt("p3", Set.of(Capability.CODING)),
            createBatchPrompt("p4", Set.of(Capability.CODING)));

        BatchAssignment result = orchestrator.routeBatch(prompts, new CheapestScoringStrategy());

        assertEquals(Map.of("p1", "pebble", "p2", "pebble", "p3", "pebble", "p4",
                "atlas"),
            result.promptToModel());
        assertTrue(result.unassignedPromptIds().isEmpty());
        assertEquals(3 * 0.6667 + 0.4, result.totalScore(), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testRouteBatchLeavesPromptsUnassignedWhenAllCapacityIsUsed() {
        VibeOrchestrator single = new VibeOrchestrator();
        single.registerModel(createModel("m1", Set.of(Capability.CODING), "1", 100000, 2));
        List<Prompt> prompts = List.of(createBatchPrompt("p1", Set.of(Capability.CODING)),
            createBatchPrompt("p2", Set.of(Capability.CODING)),
            createBatchPrompt("p3", Set.of(Capability.CODING)));

        BatchAssignment result = single.routeBatch(prompts, new CheapestScoringStrategy());

        assertEquals(Map.of("p1", "m1", "p2", "m1"), result.promptToModel());
        assertEquals(List.of("p3"), result.unassignedPromptIds());
        assertEquals(1.0, result.totalScore(), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testRouteBatchReportsUnassignedPromptsInInputOrder() {
        VibeOrchestrator single = new VibeOrchestrator();
        single.registerModel(createModel("m1", Set.of(Capability.CODING), "1", 100000, 1));
        List<Prompt> prompts = List.of(createBatchPrompt("p3", Set.of(Capability.CODING)),
            createBatchPrompt("p1", Set.of(Capability.CODING)),
            createBatchPrompt("p2", Set.of(Capability.CODING)));

        BatchAssignment result = single.routeBatch(prompts, new CheapestScoringStrategy());

        assertEquals(Map.of("p1", "m1"), result.promptToModel());
        assertEquals(List.of("p3", "p2"), result.unassignedPromptIds());
    }

    @Test
    void testRouteBatchBreaksScoreTiesByPromptIdThenModelId() {
        VibeOrchestrator tied = new VibeOrchestrator();
        tied.registerModel(createModel("b", Set.of(Capability.CODING), "1", 100000, 1));
        tied.registerModel(createModel("a", Set.of(Capability.CODING), "1", 100000, 1));
        List<Prompt> prompts = List.of(createBatchPrompt("p2", Set.of(Capability.CODING)),
            createBatchPrompt("p1", Set.of(Capability.CODING)));

        BatchAssignment result = tied.routeBatch(prompts, new CheapestScoringStrategy());

        assertEquals(Map.of("p1", "a", "p2", "b"), result.promptToModel());
    }

    @Test
    void testRouteBatchIsGreedyAndNotOptimal() {
        VibeOrchestrator greedy = new VibeOrchestrator();
        greedy.registerModel(createModel("A", Set.of(Capability.CODING, Capability.REASONING), "0.25",
            100000, 1));
        greedy.registerModel(createModel("B", Set.of(Capability.CODING), "0.5", 100000, 1));
        List<Prompt> prompts = List.of(createBatchPrompt("p1", Set.of(Capability.CODING)),
            createBatchPrompt("p2", Set.of(Capability.CODING, Capability.REASONING)));

        BatchAssignment result = greedy.routeBatch(prompts, new CheapestScoringStrategy());

        assertEquals(Map.of("p1", "A"), result.promptToModel());
        assertEquals(List.of("p2"), result.unassignedPromptIds());
        assertEquals(0.8, result.totalScore(), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testRouteBatchUsesGivenStrategyForRanking() {
        List<Prompt> prompts = List.of(createBatchPrompt("p1", Set.of(Capability.CODING)));

        BatchAssignment cheapest = orchestrator.routeBatch(prompts, new CheapestScoringStrategy());
        BatchAssignment fastest = orchestrator.routeBatch(prompts, new FastestScoringStrategy());

        assertEquals(Map.of("p1", "pebble"), cheapest.promptToModel());
        assertEquals(Map.of("p1", "bolt"), fastest.promptToModel());
    }

    @Test
    void testRouteBatchOptimalThrowsUnsupportedOperationException() {
        List<Prompt> prompts = List.of(ScoringStrategyTestData.createP1());
        CheapestScoringStrategy strategy = new CheapestScoringStrategy();

        assertThrows(UnsupportedOperationException.class, () -> orchestrator.routeBatchOptimal(prompts, strategy));
    }

    @Test
    void testAnalyzeCapabilityGapsWithNullPromptsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.analyzeCapabilityGaps(null, 1));
    }

    @Test
    void testAnalyzeCapabilityGapsWithPromptsContainingNullThrowsException() {
        List<Prompt> prompts = new ArrayList<>();
        prompts.add(null);

        assertThrows(IllegalArgumentException.class, () -> orchestrator.analyzeCapabilityGaps(prompts, 1));
    }

    @Test
    void testAnalyzeCapabilityGapsWithZeroLimitThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.analyzeCapabilityGaps(List.of(), 0));
    }

    @Test
    void testAnalyzeCapabilityGapsWithNegativeLimitThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.analyzeCapabilityGaps(List.of(), -1));
    }

    @Test
    void testAnalyzeCapabilityGapsWithEmptyPromptsReturnsEmptyList() {
        assertTrue(orchestrator.analyzeCapabilityGaps(List.of(), 5).isEmpty());
    }

    @Test
    void testAnalyzeCapabilityGapsForExampleFromTask() {
        VibeOrchestrator gaps = createGapFleet();

        List<CapabilityGap> result = gaps.analyzeCapabilityGaps(createGapPrompts(), 10);

        assertEquals(List.of(new CapabilityGap(Capability.VISION, 2),
            new CapabilityGap(Capability.FUNCTION_CALLING, 1)), result);
    }

    @Test
    void testAnalyzeCapabilityGapsRespectsLimit() {
        VibeOrchestrator gaps = createGapFleet();

        List<CapabilityGap> result = gaps.analyzeCapabilityGaps(createGapPrompts(), 1);

        assertEquals(List.of(new CapabilityGap(Capability.VISION, 2)), result);
    }

    @Test
    void testAnalyzeCapabilityGapsSortsByCountEvenWhenLaterCapabilityHasMore() {
        VibeOrchestrator gaps = createGapFleet();
        List<Prompt> prompts = List.of(createGapPrompt("q1", Set.of(Capability.CODING, Capability.VISION)),
            createGapPrompt("q2", Set.of(Capability.CODING, Capability.AUDIO)),
            createGapPrompt("q3", Set.of(Capability.AUDIO)));

        List<CapabilityGap> result = gaps.analyzeCapabilityGaps(prompts, 10);

        assertEquals(List.of(new CapabilityGap(Capability.AUDIO, 2),
            new CapabilityGap(Capability.VISION, 1)), result);
    }

    @Test
    void testAnalyzeCapabilityGapsBreaksTiesByDeclarationOrder() {
        VibeOrchestrator gaps = createGapFleet();
        List<Prompt> prompts = List.of(createGapPrompt("q1", Set.of(Capability.AUDIO)),
            createGapPrompt("q2", Set.of(Capability.VISION)));

        List<CapabilityGap> result = gaps.analyzeCapabilityGaps(prompts, 10);

        assertEquals(List.of(new CapabilityGap(Capability.VISION, 1),
            new CapabilityGap(Capability.AUDIO, 1)), result);
    }

    @Test
    void testAnalyzeCapabilityGapsIgnoresPromptMissingTwoCapabilities() {
        VibeOrchestrator gaps = createGapFleet();
        List<Prompt> prompts = List.of(createGapPrompt("q1", Set.of(Capability.VISION, Capability.AUDIO)));

        assertTrue(gaps.analyzeCapabilityGaps(prompts, 10).isEmpty());
    }

    @Test
    void testAnalyzeCapabilityGapsIgnoresAlreadyRoutablePrompts() {
        VibeOrchestrator gaps = createGapFleet();
        List<Prompt> prompts = List.of(createGapPrompt("q1", Set.of(Capability.CODING)));

        assertTrue(gaps.analyzeCapabilityGaps(prompts, 10).isEmpty());
    }

    @Test
    void testAnalyzeCapabilityGapsIgnoresPromptUnroutableBecauseOfCost() {
        VibeOrchestrator gaps = createGapFleet();
        Prompt prompt = new Prompt("q1", Set.of(Capability.CODING, Capability.VISION), 10000,
            new BigDecimal("0.5"), 2000);

        assertTrue(gaps.analyzeCapabilityGaps(List.of(prompt), 10).isEmpty());
    }

    @Test
    void testAnalyzeCapabilityGapsIgnoresPromptUnroutableBecauseOfLatency() {
        VibeOrchestrator gaps = createGapFleet();
        Prompt prompt = new Prompt("q1", Set.of(Capability.CODING, Capability.VISION), 10000,
            new BigDecimal("10.0"), 100);

        assertTrue(gaps.analyzeCapabilityGaps(List.of(prompt), 10).isEmpty());
    }

    @Test
    void testAnalyzeCapabilityGapsIgnoresPromptUnroutableBecauseOfContextWindow() {
        VibeOrchestrator gaps = createGapFleet();
        Prompt prompt = new Prompt("q1", Set.of(Capability.CODING, Capability.VISION), 500000,
            new BigDecimal("10.0"), 2000);

        assertTrue(gaps.analyzeCapabilityGaps(List.of(prompt), 10).isEmpty());
    }

    @Test
    void testAnalyzeCapabilityGapsWithNoModelsReturnsEmptyList() {
        VibeOrchestrator empty = new VibeOrchestrator();
        List<Prompt> prompts = List.of(createGapPrompt("q1", Set.of(Capability.CODING)));

        assertTrue(empty.analyzeCapabilityGaps(prompts, 10).isEmpty());
    }

    @Test
    void testAnalyzeCapabilityGapsReturnsUnmodifiableList() {
        VibeOrchestrator gaps = createGapFleet();
        List<CapabilityGap> result = gaps.analyzeCapabilityGaps(createGapPrompts(), 10);
        CapabilityGap extra = new CapabilityGap(Capability.AUDIO, 1);

        assertThrows(UnsupportedOperationException.class, () -> result.add(extra));
    }

    @Test
    void testGetFleetStatisticsWithNullPromptsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.getFleetStatistics(null));
    }

    @Test
    void testGetFleetStatisticsWithPromptsContainingNullThrowsException() {
        List<Prompt> prompts = new ArrayList<>();
        prompts.add(null);

        assertThrows(IllegalArgumentException.class, () -> orchestrator.getFleetStatistics(prompts));
    }

    @Test
    void testGetFleetStatisticsForExampleFromTask() {
        VibeOrchestrator gaps = createGapFleet();

        FleetStatistics result = gaps.getFleetStatistics(createGapPrompts());

        assertEquals(new FleetStatistics(2, Capability.CODING, Capability.CODING, "m-lang",
            75000.0), result);
    }

    @Test
    void testGetFleetStatisticsWithEmptyFleetAndNoPrompts() {
        FleetStatistics result = new VibeOrchestrator().getFleetStatistics(List.of());

        assertEquals(0, result.totalModels());
        assertNull(result.mostCommonCapability());
        assertNull(result.mostDemandedCapability());
        assertNull(result.cheapestModelId());
        assertEquals(0.0, result.averageContextWindow(), ScoringStrategyTestData.DELTA);
    }

    @Test
    void testGetFleetStatisticsWithEmptyFleetStillCountsDemand() {
        List<Prompt> prompts = List.of(createGapPrompt("q1", Set.of(Capability.AUDIO)));

        FleetStatistics result = new VibeOrchestrator().getFleetStatistics(prompts);

        assertNull(result.mostCommonCapability());
        assertEquals(Capability.AUDIO, result.mostDemandedCapability());
    }

    @Test
    void testGetFleetStatisticsWithoutPromptsHasNoMostDemandedCapability() {
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals(4, result.totalModels());
        assertEquals(Capability.CODING, result.mostCommonCapability());
        assertNull(result.mostDemandedCapability());
        assertEquals("spark", result.cheapestModelId());
    }

    @Test
    void testGetFleetStatisticsAverageContextWindowOverAllModels() {
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals((200000 + 100000 + 60000 + 32000) / 4.0, result.averageContextWindow(),
            ScoringStrategyTestData.DELTA);
    }

    @Test
    void testGetFleetStatisticsCheapestModelDoesNotDependOnRegistrationOrder() {
        VibeOrchestrator cheapFirst = new VibeOrchestrator();
        cheapFirst.registerModel(createModel("cheap", Set.of(Capability.CODING), "1", 5000,
            1));
        cheapFirst.registerModel(createModel("pricey", Set.of(Capability.CODING), "2", 5000,
            1));
        VibeOrchestrator pricyFirst = new VibeOrchestrator();
        pricyFirst.registerModel(createModel("pricey", Set.of(Capability.CODING), "2", 5000,
            1));
        pricyFirst.registerModel(createModel("cheap", Set.of(Capability.CODING), "1", 5000,
            1));

        assertEquals("cheap", cheapFirst.getFleetStatistics(List.of()).cheapestModelId());
        assertEquals("cheap", pricyFirst.getFleetStatistics(List.of()).cheapestModelId());
    }

    @Test
    void testGetFleetStatisticsCheapestModelTieGoesToSmallerId() {
        VibeOrchestrator tied = new VibeOrchestrator();
        tied.registerModel(createModel("b", Set.of(Capability.CODING), "1.0", 5000, 1));
        tied.registerModel(createModel("a", Set.of(Capability.CODING), "1.00", 5000, 1));
        tied.registerModel(createModel("c", Set.of(Capability.CODING), "1", 5000, 1));

        assertEquals("a", tied.getFleetStatistics(List.of()).cheapestModelId());
    }

    @Test
    void testGetFleetStatisticsMostCommonCapabilityPicksHighestCount() {
        VibeOrchestrator common = new VibeOrchestrator();
        common.registerModel(createModel("m1", Set.of(Capability.CODING, Capability.REASONING), "1",
            5000, 1));
        common.registerModel(createModel("m2", Set.of(Capability.REASONING), "1", 5000, 1));

        assertEquals(Capability.REASONING, common.getFleetStatistics(List.of()).mostCommonCapability());
    }

    @Test
    void testGetFleetStatisticsMostCommonCapabilityTieGoesToFirstDeclared() {
        VibeOrchestrator tied = new VibeOrchestrator();
        tied.registerModel(createModel("m1", Set.of(Capability.REASONING), "1", 5000, 1));
        tied.registerModel(createModel("m2", Set.of(Capability.VISION), "1", 5000, 1));

        assertEquals(Capability.VISION, tied.getFleetStatistics(List.of()).mostCommonCapability());
    }

    @Test
    void testGetFleetStatisticsMostDemandedCapabilityPicksHighestCount() {
        List<Prompt> prompts = List.of(createGapPrompt("q1", Set.of(Capability.CODING, Capability.AUDIO)),
            createGapPrompt("q2", Set.of(Capability.AUDIO)));

        assertEquals(Capability.AUDIO, orchestrator.getFleetStatistics(prompts).mostDemandedCapability());
    }

    @Test
    void testGetFleetStatisticsMostDemandedCapabilityTieGoesToFirstDeclared() {
        List<Prompt> prompts = List.of(createGapPrompt("q1", Set.of(Capability.AUDIO)),
            createGapPrompt("q2", Set.of(Capability.VISION)));

        assertEquals(Capability.VISION, orchestrator.getFleetStatistics(prompts).mostDemandedCapability());
    }

    @Test
    void testGetFleetStatisticsMostDemandedCapabilityCountsUnroutablePrompts() {
        List<Prompt> prompts = List.of(createGapPrompt("q1", Set.of(Capability.AUDIO)),
            createGapPrompt("q2", Set.of(Capability.AUDIO)),
            createGapPrompt("q3", Set.of(Capability.CODING)));

        assertEquals(Capability.AUDIO, orchestrator.getFleetStatistics(prompts).mostDemandedCapability());
    }

    private Model createModel(String id, String cost, int latency, int context) {
        return new Model(id, Set.of(Capability.CODING), new BigDecimal(cost), latency, context, 0.5,
            1);
    }

    private Prompt createPrompt(Set<Capability> capabilities, int tokens, String maxCost, int maxLatency) {
        return new Prompt("p", capabilities, tokens, new BigDecimal(maxCost), maxLatency);
    }

    private Model createModel(String id, Set<Capability> capabilities, String cost, int context,
                              int capacity) {
        return new Model(id, capabilities, new BigDecimal(cost), 100, context, 0.5, capacity);
    }

    private Prompt createBatchPrompt(String id, Set<Capability> capabilities) {
        return new Prompt(id, capabilities, 40000, new BigDecimal("5.00"), 3000);
    }

    private Prompt createGapPrompt(String id, Set<Capability> capabilities) {
        return new Prompt(id, capabilities, 10000, new BigDecimal("10.0"), 2000);
    }

    private VibeOrchestrator createGapFleet() {
        VibeOrchestrator gaps = new VibeOrchestrator();
        gaps.registerModel(new Model("m-code", Set.of(Capability.CODING, Capability.REASONING),
            new BigDecimal("2.0"), 500, 100000, 0.90, 3));
        gaps.registerModel(new Model("m-lang", Set.of(Capability.MULTILINGUAL, Capability.CODING),
            new BigDecimal("1.0"), 400, 50000, 0.80, 3));

        return gaps;
    }

    private List<Prompt> createGapPrompts() {
        return List.of(createGapPrompt("q1", Set.of(Capability.CODING, Capability.VISION)),
            createGapPrompt("q2", Set.of(Capability.VISION)),
            createGapPrompt("q3", Set.of(Capability.CODING, Capability.FUNCTION_CALLING)),
            createGapPrompt("q4", Set.of(Capability.CODING)),
            createGapPrompt("q5", Set.of(Capability.VISION, Capability.FUNCTION_CALLING)));
    }

    private List<String> idsOf(List<Model> models) {
        List<String> ids = new ArrayList<>();
        for (Model model : models) {
            ids.add(model.id());
        }

        return ids;
    }
}
