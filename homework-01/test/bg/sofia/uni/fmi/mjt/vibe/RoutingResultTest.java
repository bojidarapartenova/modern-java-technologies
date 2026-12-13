package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RoutingResultTest {
    @Test
    void testRoutingResultWithNullPromptThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(null, createModel("m1"), 1, createValidAlternatives()));
    }

    @Test
    void testRoutingResultWithNullChosenModelThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(createPrompt(), null, 1, createValidAlternatives()));
    }

    @Test
    void testRoutingResultWithNegativeScoreThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(createPrompt(), createModel("m1"), -1, createValidAlternatives()));
    }

    @Test
    void testRoutingResultWithPositiveInfinityScoreThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(createPrompt(), createModel("m1"), Double.POSITIVE_INFINITY,
                createValidAlternatives()));
    }

    @Test
    void testRoutingResultWithNegativeInfinityScoreThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(createPrompt(), createModel("m1"), Double.NEGATIVE_INFINITY,
                createValidAlternatives()));
    }

    @Test
    void testRoutingResultWithNaNScoreThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(createPrompt(), createModel("m1"), Double.NaN, createValidAlternatives()));
    }

    @Test
    void testRoutingResultWithNullAlternativesThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(createPrompt(), createModel("m1"), 1, null));
    }

    @Test
    void testRoutingResultWithAlternativesContainingNullThrowsException() {
        List<Model> invalidAlternatives = new ArrayList<>();
        invalidAlternatives.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(createPrompt(), createModel("m1"), 1, invalidAlternatives));
    }

    @Test
    void testRoutingResultWithEmptyAlternativesAndZeroScoreIsValid() {
        List<Model> emptyAlternatives = new ArrayList<>();

        RoutingResult routingResult = new RoutingResult(createPrompt(), createModel("m1"),
            0, emptyAlternatives);

        assertTrue(routingResult.alternatives().isEmpty());
        assertEquals(0, routingResult.score());
    }

    @Test
    void testRoutingResultWithValidArguments() {
        RoutingResult routingResult = new RoutingResult(createPrompt(), createModel("m1"),
            1, createValidAlternatives());

        assertEquals(createPrompt(), routingResult.prompt());
        assertEquals(createModel("m1"), routingResult.chosenModel());
        assertEquals(1, routingResult.score());
        assertEquals(createValidAlternatives(), routingResult.alternatives());
    }

    @Test
    void testRoutingResultMakesDefensiveCopyOfAlternatives() {
        List<Model> alternatives = createValidAlternatives();

        RoutingResult routingResult = new RoutingResult(createPrompt(), createModel("m1"),
            1, alternatives);

        alternatives.add(createModel("m2"));

        assertEquals(2, routingResult.alternatives().size());
    }

    @Test
    void testRoutingResultReturnsUnmodifiableListAlternatives() {
        RoutingResult routingResult = new RoutingResult(createPrompt(), createModel("m1"),
            1, createValidAlternatives());

        List<Model> alternatives = routingResult.alternatives();

        assertThrows(UnsupportedOperationException.class, () -> alternatives.add(createModel("m2")));
    }

    private Prompt createPrompt() {
        Set<Capability> capabilities = new HashSet<>();
        capabilities.add(Capability.CODING);

        return new Prompt("p1", capabilities, 1, BigDecimal.ONE, 1);
    }

    private Model createModel(String id) {
        Set<Capability> capabilities = new HashSet<>();
        capabilities.add(Capability.CODING);

        return new Model(id, capabilities, BigDecimal.ONE, 1, 1, 1, 1);
    }

    private List<Model> createValidAlternatives() {
        List<Model> alternatives = new ArrayList<>();
        alternatives.add(createModel("a1"));
        alternatives.add(createModel("a2"));

        return alternatives;
    }
}
