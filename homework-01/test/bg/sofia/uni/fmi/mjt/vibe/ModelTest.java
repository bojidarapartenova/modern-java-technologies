package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ModelTest {
    @Test
    void testModelWithNullIdThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model(null,
            createValidCapabilities(), BigDecimal.ONE, 1, 1, 1, 1));
    }

    @Test
    void testModelWithBlankIdThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model(" ",
            createValidCapabilities(), BigDecimal.ONE, 1, 1, 1, 1));
    }

    @Test
    void testModelWithNullCapabilitiesThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            null, BigDecimal.ONE, 1, 1, 1, 1));
    }

    @Test
    void testModelWithEmptyCapabilitiesThrowsException() {
        Set<Capability> emptyCapabilities = new HashSet<>();

        assertThrows(IllegalArgumentException.class, () -> new Model("1", emptyCapabilities,
            BigDecimal.ONE, 1, 1, 1, 1));
    }

    @Test
    void testModelWithCapabilitiesContainingNullThrowsException() {
        Set<Capability> invalidCapabilities = new HashSet<>();
        invalidCapabilities.add(null);

        assertThrows(IllegalArgumentException.class, () -> new Model("1", invalidCapabilities,
            BigDecimal.ONE, 1, 1, 1, 1));
    }

    @Test
    void testModelWithNullCostPerTokenThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), null, 1, 1, 1, 1));
    }

    @Test
    void testModelWithNegativeCostPerTokenThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.valueOf(-1), 1, 1, 1, 1));
    }

    @Test
    void testModelWithNegativeLatencyMillisThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.ONE, -1, 1, 1, 1));
    }

    @Test
    void testModelWithZeroWindowTokensThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.ONE, 1, 0, 1, 1));
    }

    @Test
    void testModelWithNegativeWindowTokensThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.ONE, 1, -1, 1, 1));
    }

    @Test
    void testModelWithPositiveInfinityQualityScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.ONE, 1, 1,
            Double.POSITIVE_INFINITY, 1));
    }

    @Test
    void testModelWithNegativeInfinityQualityScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.ONE, 1, 1,
            Double.NEGATIVE_INFINITY, 1));
    }

    @Test
    void testModelWithNaNQualityScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.ONE, 1, 1,
            Double.NaN, 1));
    }

    @Test
    void testModelWithNegativeQualityScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.ONE, 1, 1, -0.1, 1));
    }

    @Test
    void testModelWithQualityScoreAboveOneThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.ONE, 1, 1, 1.1, 1));
    }

    @Test
    void testModelWithZeroCapacityThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("1",
            createValidCapabilities(), BigDecimal.ONE, 1, 1, 1, 0));
    }

    @Test
    void testModelWithValidArguments() {
        Set<Capability> validCapabilities = createValidCapabilities();

        Model model = new Model("1", validCapabilities, BigDecimal.ONE,
            1, 1, 1, 1);

        assertEquals("1", model.id());
        assertEquals(validCapabilities, model.capabilities());
        assertEquals(BigDecimal.ONE, model.costPerKToken());
        assertEquals(1, model.latencyMillis());
        assertEquals(1, model.contextWindowTokens());
        assertEquals(1, model.qualityScore());
        assertEquals(1, model.capacity());
    }

    @Test
    void testModelMakesDefensiveCopyOfCapabilities() {
        Set<Capability> validCapabilities = createValidCapabilities();

        Model model = new Model("1", validCapabilities, BigDecimal.ONE,
            1, 1, 1, 1);

        validCapabilities.add(Capability.AUDIO);

        assertEquals(2, model.capabilities().size());
    }

    @Test
    void testCapabilitiesGetterReturnsUnmodifiableSet() {
        Model model = new Model("1", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 1);

        Set<Capability> capabilities = model.capabilities();

        assertThrows(UnsupportedOperationException.class, () -> capabilities.add(Capability.AUDIO));
    }

    @Test
    void testEqualsWithSameModelReturnsTrue() {
        Model model = new Model("1", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 1);

        assertEquals(model, model);
    }

    @Test
    void testEqualsWithDifferentTypesReturnsFalse() {
        Model model = new Model("1", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 1);

        assertNotEquals("model", model);
    }

    @Test
    void testEqualsWithNullObjReturnsFalse() {
        Model model = new Model("1", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 1);

        assertNotEquals(null, model);
    }

    @Test
    void testEqualsWithEqualIdsReturnsTrue() {
        Model model1 = new Model("1", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 1);

        Model model2 = new Model("1", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 2);

        assertEquals(model1, model2);
    }

    @Test
    void testEqualsWithDifferentIdsReturnsFalse() {
        Model model1 = new Model("1", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 1);

        Model model2 = new Model("2", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 1);

        assertNotEquals(model1, model2);
    }

    @Test
    void testHashCodeWithEqualModelsIsEqual() {
        Model model1 = new Model("1", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 1);

        Model model2 = new Model("1", createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 2);

        assertEquals(model1.hashCode(), model2.hashCode());
    }

    @Test
    void testHashCodeReturnsIdHashCode() {
        String id = "1";
        Model model = new Model(id, createValidCapabilities(), BigDecimal.ONE,
            1, 1, 1, 1);

        assertEquals(id.hashCode(), model.hashCode());
    }

    private Set<Capability> createValidCapabilities() {
        Set<Capability> validCapabilities = new HashSet<>();
        validCapabilities.add(Capability.CODING);
        validCapabilities.add(Capability.VISION);

        return validCapabilities;
    }
}
