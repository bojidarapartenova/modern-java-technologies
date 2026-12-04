
package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.AnsiColorCellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DefaultAsciiArtConverterTest {

    private final BrightnessConverter brightnessConverter = new LuminanceBrightness();
    private final CharacterRamp ramp = new DensityRamp();

    private final CellRenderer ansiColorCellRenderer = new AnsiColorCellRenderer();
    private final CellRenderer plainCellRenderer = new PlainCellRenderer();

    private final DefaultAsciiArtConverter converter =
        new DefaultAsciiArtConverter(brightnessConverter, ramp, plainCellRenderer);

    @Test
    void testDefaultAsciiArtConverterWithNullBrightnessConverterThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new DefaultAsciiArtConverter(null, ramp, plainCellRenderer));
    }

    @Test
    void testDefaultAsciiArtConverterWithNullRampThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new DefaultAsciiArtConverter(brightnessConverter, null, plainCellRenderer));
    }

    @Test
    void testDefaultAsciiArtConverterWithNullCellRendererThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new DefaultAsciiArtConverter(brightnessConverter, ramp, null));
    }

    @Test
    void testConvertWithNullImageThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> converter.convert(null, 20));
    }

    @Test
    void testConvertWithNonPositiveOutputWidthThrowsException() {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

        assertThrows(IllegalArgumentException.class,
            () -> converter.convert(image, 0));

        assertThrows(IllegalArgumentException.class,
            () -> converter.convert(image, -1));
    }

    @Test
    void testConvertWithOutputWidthGreaterThanImageWidthThrowsException() {
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

        assertThrows(IllegalArgumentException.class,
            () -> converter.convert(image, 11));
    }

    @Test
    void testConvertWithSingleCellReturnsAsciiCharacter() {
        BufferedImage image = new BufferedImage(2, 4, BufferedImage.TYPE_INT_RGB);

        String result = converter.convert(image, 1);

        assertEquals(1, result.length());
    }

    @Test
    void testConvertWithMultipleColumnsReturnsCorrectNumberOfCharacters() {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);

        String result = converter.convert(image, 2);

        assertEquals(2, result.length());
    }

    @Test
    void testConvertWithMultipleRowsReturnsCorrectNumberOfRows() {
        BufferedImage image = new BufferedImage(4, 8, BufferedImage.TYPE_INT_RGB);

        String result = converter.convert(image, 2);

        assertEquals(2, result.split("\n").length);
    }

    @Test
    void testConvertWithDifferentBrightnessValuesStretchesBrightness() {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 2; x++) {
                image.setRGB(x, y, 0x000000);
            }

            for (int x = 2; x < 4; x++) {
                image.setRGB(x, y, 0xFFFFFF);
            }
        }

        String result = converter.convert(image, 2);

        assertEquals(2, result.length());
        assertTrue(result.charAt(0) != result.charAt(1));
    }

    @Test
    void testConvertWithEqualBrightnessValuesDoesNotStretch() {
        BufferedImage image = new BufferedImage(2, 4, BufferedImage.TYPE_INT_RGB);

        String result = converter.convert(image, 1);

        assertEquals(1, result.length());
    }

    @Test
    void testConvertWithPlainCellRenderer() {
        DefaultAsciiArtConverter plainConverter =
            new DefaultAsciiArtConverter(brightnessConverter, ramp, plainCellRenderer);

        BufferedImage image = new BufferedImage(4, 8, BufferedImage.TYPE_INT_RGB);

        String result = plainConverter.convert(image, 2);

        assertEquals(2, result.split("\n")[0].length());
        assertEquals(2, result.split("\n").length);
    }

    @Test
    void testConvertWithAnsiColorCellRenderer() {
        DefaultAsciiArtConverter ansiConverter =
            new DefaultAsciiArtConverter(brightnessConverter, ramp, ansiColorCellRenderer);

        BufferedImage image = new BufferedImage(2, 4, BufferedImage.TYPE_INT_RGB);

        String result = ansiConverter.convert(image, 1);

        assertTrue(result.length() > 1);
    }
}
