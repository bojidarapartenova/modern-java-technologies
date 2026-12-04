package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PlainCellRendererTest {
    private final PlainCellRenderer renderer = new PlainCellRenderer();

    @Test
    void testAppendCellWithNullOutputThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->renderer.appendCell(null, ' ', 0));
    }

    @Test
    void testAppendCellWithValidArgumentsAppendsSymbol() {
        StringBuilder output = new StringBuilder("@%#");

        renderer.appendCell(output, '*', 0);

        assertEquals("@%#*", output.toString());
    }
}
