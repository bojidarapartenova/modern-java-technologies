package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.render.AnsiColorCellRenderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AnsiColorCellRendererTest {
    private final AnsiColorCellRenderer renderer = new AnsiColorCellRenderer();

    @Test
    void testAppendCellWithNullOutputThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->renderer.appendCell(null, ' ', 0));
    }

    @Test
    void testAppendCellAppendsCorrectAnsiColorAndSymbol() {
        StringBuilder output = new StringBuilder();

        renderer.appendCell(output, '@', 0xFF0000);

        assertEquals("\u001B[38;2;255;0;0m@", output.toString());
    }

    @Test
    void testEndRowWithNullOutputThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->renderer.endRow(null));
    }

    @Test
    void testEndRowAppendsCorrectSymbols() {
        StringBuilder output = new StringBuilder("@#*");

        renderer.endRow(output);

        assertEquals("@#*\u001B[0m", output.toString());
    }
}
