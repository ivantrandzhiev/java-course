package bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnsiColorCellRendererTest {

    private CellRenderer renderer;
    private StringBuilder output;

    @BeforeEach
    void setUp() {
        renderer = new AnsiColorCellRenderer();
        output = new StringBuilder();
    }

    @Test
    void testAppendCellWithMixedColor() {
        Color color = new Color(100, 150, 200);

        renderer.appendCell(output, '@', color.getRGB());

        assertEquals("\u001B[38;2;100;150;200m@", output.toString(),
                "Symbol should be preceded by the correct ANSI color sequence");
    }

    @Test
    void testAppendCellWithMultipleSymbols() {
        renderer.appendCell(output, '#', Color.BLACK.getRGB());
        renderer.appendCell(output, ' ', Color.WHITE.getRGB());

        String expected = "\u001B[38;2;0;0;0m#" + "\u001B[38;2;255;255;255m ";

        assertEquals(expected, output.toString(), "Each symbol should have its own ANSI color sequence");
    }

    @Test
    void testAppendCellWithNullOutput() {
        assertThrows(IllegalArgumentException.class,
                () -> renderer.appendCell(null, '@', Color.BLACK.getRGB()),
                "Null output should be rejected");
    }

    @Test
    void testEndRowAppendsAnsiReset() {
        output.append("@#.");

        renderer.endRow(output);

        assertEquals("@#.\u001B[0m", output.toString(),
                "ANSI reset sequence should be appended at the end of the row");
    }

    @Test
    void testEndRowWithNullOutput() {
        assertThrows(IllegalArgumentException.class, () -> renderer.endRow(null),
                "Null output should be rejected when ending a row");
    }
}