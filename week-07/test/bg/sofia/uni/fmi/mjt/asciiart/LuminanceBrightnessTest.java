package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LuminanceBrightnessTest {
    private final LuminanceBrightness luminanceBrightness = new LuminanceBrightness();

    @Test
    void testBrightnessWithBlack() {
        int black = 0x000000;

        assertEquals(0, luminanceBrightness.brightness(black));
    }

    @Test
    void testBrightnessWithWhite() {
        int white = 0xFFFFFF;

        assertEquals(255, luminanceBrightness.brightness(white));
    }

    @Test
    void testBrightnessWithRed() {
        int red = 0xFF0000;

        assertEquals(76, luminanceBrightness.brightness(red));
    }

    @Test
    void testBrightnessWithGreen() {
        int green = 0x00FF00;

        assertEquals(150, luminanceBrightness.brightness(green));
    }

    @Test
    void testBrightnessWithBlue() {
        int blue = 0x0000FF;

        assertEquals(29, luminanceBrightness.brightness(blue));
    }
}
