package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CapabilityGapTest {
    @Test
    void testCapabilityGapWithNullCapabilityThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new CapabilityGap(null, 1));
    }

    @Test
    void testCapabilityGapWithNegativeUnlockedPromptCountThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new CapabilityGap(Capability.CODING, -1));
    }

    @Test
    void testCapabilityGapWithZeroUnlockedPromptCountIsValid() {
        CapabilityGap capabilityGap = new CapabilityGap(Capability.CODING, 0);

        assertEquals(0, capabilityGap.unlockedPromptCount());
    }

    @Test
    void testCapabilityGapWithValidArguments() {
        CapabilityGap capabilityGap = new CapabilityGap(Capability.CODING, 1);

        assertEquals(Capability.CODING, capabilityGap.capability());
        assertEquals(1, capabilityGap.unlockedPromptCount());
    }
}
