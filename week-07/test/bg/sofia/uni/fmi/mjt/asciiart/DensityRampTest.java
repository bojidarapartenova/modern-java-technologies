package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DensityRampTest {
    private final DensityRamp defaultRamp = new DensityRamp();
    private final DensityRamp invertedRamp = new DensityRamp(true);

    @Test
    void testCharForUnderBottomLimit() {
        assertThrows(IllegalArgumentException.class, ()-> defaultRamp.charFor(-1));
    }

    @Test
    void testCharForAboveTopLimit() {
        assertThrows(IllegalArgumentException.class, ()->defaultRamp.charFor(256));
    }

    @Test
    void testCharForDefaultDarkestBrightnessReturnsDensestChar() {
        assertEquals('@', defaultRamp.charFor(0));
    }

    @Test
    void testCharForDefaultBrightestBrightnessReturnsLightestChar() {
        assertEquals(' ', defaultRamp.charFor(255));
    }

    @Test
    void testCharForInvertedDarkestBrightnessReturnsLightestChar() {
        assertEquals(' ', invertedRamp.charFor(0));
    }

    @Test
    void testCharForInvertedBrightestBrightnessReturnsDensestChar() {
        assertEquals('@', invertedRamp.charFor(255));
    }
}
