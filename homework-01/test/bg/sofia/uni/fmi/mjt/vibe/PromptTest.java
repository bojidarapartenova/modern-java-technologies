package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PromptTest {
    @Test
    void testPromptWithNullIdThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(null, createValidCapabilities(), 1, BigDecimal.ONE, 1));
    }

    @Test
    void testPromptWithBlankIdThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(" ", createValidCapabilities(), 1, BigDecimal.ONE, 1));
    }

    @Test
    void testPromptWithNullRequiredCapabilitiesThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("1", null, 1, BigDecimal.ONE, 1));
    }

    @Test
    void testPromptWithEmptyRequiredCapabilitiesThrowsException() {
        Set<Capability> emptyRequiredCapabilities = new HashSet<>();

        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("1", emptyRequiredCapabilities, 1, BigDecimal.ONE, 1));
    }

    @Test
    void testPromptWithRequiredCapabilitiesContainingNullThrowsException() {
        Set<Capability> invalidRequiredCapabilities = new HashSet<>();
        invalidRequiredCapabilities.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("1", invalidRequiredCapabilities, 1, BigDecimal.ONE, 1));
    }

    @Test
    void testPromptWithZeroEstimatedTokensThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("1", createValidCapabilities(), 0, BigDecimal.ONE, 1));
    }

    @Test
    void testPromptWithNegativeEstimatedTokensThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("1", createValidCapabilities(), -1, BigDecimal.ONE, 1));
    }

    @Test
    void testPromptWithNullMaxCostPerTokenThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("1", createValidCapabilities(), 1, null, 1));
    }

    @Test
    void testPromptWithNegativeMaxCostPerTokenThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("1", createValidCapabilities(), 1, BigDecimal.valueOf(-1),
                1));
    }

    @Test
    void testPromptWithNegativeMaxLatencyMillisThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("1", createValidCapabilities(), 1, BigDecimal.ONE, -1));
    }

    @Test
    void testPromptWithValidArguments() {
        Prompt prompt = new Prompt("1", createValidCapabilities(), 1,
            BigDecimal.ONE, 1);

        assertEquals("1", prompt.id());
        assertEquals(createValidCapabilities(), prompt.requiredCapabilities());
        assertEquals(1, prompt.estimatedTokens());
        assertEquals(BigDecimal.ONE, prompt.maxCostPerKToken());
        assertEquals(1, prompt.maxLatencyMillis());
    }

    @Test
    void testPromptMakesDefensiveCopyOfRequiredCapabilities() {
        Set<Capability> requiredCapabilities = createValidCapabilities();

        Prompt prompt = new Prompt("1", requiredCapabilities, 1,
            BigDecimal.ONE, 1);

        requiredCapabilities.add(Capability.AUDIO);

        assertEquals(2, prompt.requiredCapabilities().size());
    }

    @Test
    void testPromptReturnsUnmodifiableSetRequiredCapabilities() {
        Prompt prompt = new Prompt("1", createValidCapabilities(), 1,
            BigDecimal.ONE, 1);

        Set<Capability> requiredCapabilities = prompt.requiredCapabilities();

        assertThrows(UnsupportedOperationException.class, () -> requiredCapabilities.add(Capability.AUDIO));
    }

    private Set<Capability> createValidCapabilities() {
        Set<Capability> validCapabilities = new HashSet<>();
        validCapabilities.add(Capability.CODING);
        validCapabilities.add(Capability.VISION);

        return validCapabilities;
    }
}
